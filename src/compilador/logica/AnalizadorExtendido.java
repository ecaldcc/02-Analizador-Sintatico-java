package compilador.logica;

import compilador.model.Produccion;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AnalizadorExtendido añade a Analizador:
 *  - Eliminacion de recursividad por la izquierda
 *  - Calculo de funcion PRIMERO y SEGUNDA
 *  - Generacion e impresion de la Matriz de Simbolos LL1
 */
public class AnalizadorExtendido extends Analizador {
    private final Map<String, Set<String>> first  = new LinkedHashMap<>();
    private final Map<String, Set<String>> follow = new LinkedHashMap<>();
    public  final String EPSILON = "e";
    public  final String EOF     = "$";

    /**
     * Elimina la recursividad izquierda de todas las variables de la gramatica.
     * Intercala cada A' justo despues de su A original, para que se imprima en orden y evitar que las primas se 
     * impriman al final
     */
 
    public void eliminarRecursividadIzquierda() {
        List<Produccion> nuevas = new ArrayList<>();

        // aca capturo el orden inicial de las variables
        List<String> baseOrderList = new ArrayList<>(getVariables());
        Map<String, Integer> baseIndex = new HashMap<>();
        for (int i = 0; i < baseOrderList.size(); i++) {
            baseIndex.put(baseOrderList.get(i), i);
        }

        // Lista de variables base a procesar
        List<String> varsOrig = new ArrayList<>(baseOrderList);

        // Comparator por orden base y luego primas
        Comparator<String> comp = Comparator
            .comparingInt((String v) -> baseIndex.get(v.replace("'", "")))
            .thenComparingInt(v -> v.contains("'") ? 1 : 0);

        // Procesamiento
        for (String A : varsOrig) {
            List<List<String>> directas   = new ArrayList<>();
            List<List<String>> noDirectas = new ArrayList<>();

            // Separar producciones
            for (Produccion p : getProducciones()) {
                if (!p.getVariable().equals(A)) continue;
                List<String> cuerpo = p.getProduccion();
                if (!cuerpo.isEmpty() && cuerpo.get(0).equals(A)) {
                    directas.add(cuerpo.subList(1, cuerpo.size()));
                } else {
                    noDirectas.add(cuerpo);
                }
            }

            if (!directas.isEmpty()) {
                String Aprima = A + "'";
                getVariables().add(Aprima);

                // A -> beta Aprima
                for (List<String> beta : noDirectas) {
                    List<String> prod = new ArrayList<>(beta);
                    prod.add(Aprima);
                    nuevas.add(new Produccion(A, prod));
                }
                // A prima -> alpha A prima
                for (List<String> alpha : directas) {
                    List<String> prod = new ArrayList<>(alpha);
                    prod.add(Aprima);
                    nuevas.add(new Produccion(Aprima, prod));
                }
                // A prima -> epsilon
                nuevas.add(new Produccion(Aprima, List.of(EPSILON)));
            } else {
                // Sin recursividad, conservar
                for (Produccion p : getProducciones()) {
                    if (p.getVariable().equals(A)) {
                        nuevas.add(p);
                    }
                }
            }
        }

        // Actualizar producciones
        getProducciones().clear();
        getProducciones().addAll(nuevas);

        // Reordenar variables
        getVariables().sort(comp);
    }

    /**
     * Calculo de la funcion (conjunto) PRIMERO para todas las variables.
     */
    public void calcularFirst() {
        first.clear();
        for (String A : getVariables()) {
            first.put(A, new LinkedHashSet<>());
        }

        boolean cambiado;
        do {
            cambiado = false;
            for (Produccion p : getProducciones()) {
                String A = p.getVariable();
                List<String> cuerpo = p.getProduccion();

                boolean todosEpsilon = true;
                for (String X : cuerpo) {
                    Set<String> fX = esVariable(X) ? first.get(X) : Set.of(X);
                    for (String t : fX) {
                        if (!t.equals(EPSILON)) {
                            cambiado |= first.get(A).add(t);
                        }
                    }
                    if (!fX.contains(EPSILON)) {
                        todosEpsilon = false;
                        break;
                    }
                }
                if (todosEpsilon) {
                    cambiado |= first.get(A).add(EPSILON);
                }
            }
        } while (cambiado);
    }

    /**
     * Calculo de la funcion (conjunto) SEGUNDO para todas las variables.
     */
    public void calcularFollow() {
        follow.clear();
        for (String A : getVariables()) {
            follow.put(A, new LinkedHashSet<>());
        }
        String inicial = getVariables().get(0);
        follow.get(inicial).add(EOF);

        boolean cambiado;
        do {
            cambiado = false;
            for (Produccion p : getProducciones()) {
                String A = p.getVariable();
                List<String> cuerpo = p.getProduccion();

                for (int i = 0; i < cuerpo.size(); i++) {
                    String B = cuerpo.get(i);
                    if (!esVariable(B)) continue;

                    List<String> resto = cuerpo.subList(i+1, cuerpo.size());
                    Set<String> firstBeta = calcularFirstDeCadena(resto);

                    for (String t : firstBeta) {
                        if (!t.equals(EPSILON)) {
                            cambiado |= follow.get(B).add(t);
                        }
                    }
                    if (resto.isEmpty() || firstBeta.contains(EPSILON)) {
                        for (String t : follow.get(A)) {
                            cambiado |= follow.get(B).add(t);
                        }
                    }
                }
            }
        } while (cambiado);
    }

    /**
     * Genera la matriz predictiva LL(1) o TABLA DE SIMBOLOS.
     */
    public Map<String, Map<String, String>> generarTablaPredictiva() {
        Map<String, Map<String, String>> tabla = new LinkedHashMap<>();

        // Columnas
        List<String> termCols = getTerminales().stream()
            .map(this::normalizar)
            .filter(t -> !t.equals(EPSILON))
            .distinct()
            .collect(Collectors.toList());
        termCols.add(EOF);

        // Inicializar filas
        for (String A : getVariables()) {
            Map<String, String> fila = new LinkedHashMap<>();
            for (String col : termCols) fila.put(col, "");
            tabla.put(A, fila);
        }

        // Rellenar
        for (Produccion p : getProducciones()) {
            String A = p.getVariable();
            List<String> alpha = p.getProduccion();
            Set<String> firstAlpha = calcularFirstDeCadena(alpha);
            List<String> alphaNorm = alpha.stream()
                                          .map(this::normalizar)
                                          .collect(Collectors.toList());
            String cuerpoStr = String.join(" ", alphaNorm);

            for (String a : firstAlpha) {
                if (!a.equals(EPSILON)) {
                    tabla.get(A).put(normalizar(a), cuerpoStr);
                }
            }
            if (firstAlpha.contains(EPSILON)) {
                for (String b : follow.get(A)) {
                    tabla.get(A).put(normalizar(b), cuerpoStr);
                }
            }
        }
        return tabla;
    }

    

    // Metodos auxiliares publicos para acceso desde Ventana
    public Set<String> calcularFirstDeCadena(List<String> sec) {
        Set<String> res = new LinkedHashSet<>();
        boolean todosEpsilon = true;
        for (String X : sec) {
            Set<String> fX = esVariable(X) ? first.get(X) : Set.of(X);
            for (String t : fX) if (!t.equals(EPSILON)) res.add(t);
            if (!fX.contains(EPSILON)) { todosEpsilon = false; break; }
        }
        if (todosEpsilon) res.add(EPSILON);
        return res;
    }

    public String normalizar(String sym) {
        if (sym.startsWith("'") && sym.endsWith("'")) {
            return sym.substring(1, sym.length() - 1);
        }
        return sym;
    }

    private boolean esVariable(String s) {
        return getVariables().contains(s);
    }

    public Map<String, Set<String>> getFirst() {
        return first;
    }
    public Map<String, Set<String>> getFollow() {
        return follow;
    }
}
