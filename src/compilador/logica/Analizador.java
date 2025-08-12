package compilador.logica;

import compilador.model.Produccion;
import java.util.*;
import javax.swing.JOptionPane;

public class Analizador {
    private List<String> variables = new ArrayList<>();
    private List<String> terminales = new ArrayList<>();
    private List<Produccion> producciones = new ArrayList<>();

    /** Analiza el texto de la gramatica y rellena variables, terminales y producciones. */
    public void analizarTexto(String texto) {
        variables.clear();
        terminales.clear();
        producciones.clear();

        // Validacin inicial: para entradas vacias 
        if (texto == null || texto.trim().isEmpty()) {
            mostrarError("Por favor ingrese una gramatica valida.");
            return;
        }

        // paso 1: juntar todas las variables
        LinkedHashSet<String> varsLHS = new LinkedHashSet<>();
        for (String linea : texto.split("\n")) {
            linea = linea.trim();
            if (linea.isEmpty()) continue;
            if (!linea.contains(":")) {
                mostrarError("Error: La linea '" + linea + "' no contiene ':' y no es una produccion valida.");
                return;
            }

            String[] partes = linea.split(":", 2);
            String var = partes[0].trim();
            if (!var.matches("[A-Za-z0-9]+'?")) {
                mostrarError("Error: La variable '" + var + "' no es valida.");
                return;
            }
            varsLHS.add(var);
        }

        // paso 2: parsear producciones
        LinkedHashSet<String> terminalesOrdenadas = new LinkedHashSet<>();
        for (String linea : texto.split("\n")) {
            linea = linea.trim();
            if (linea.isEmpty() || !linea.contains(":")) continue;

            String[] partes = linea.split(":", 2);
            String variable = partes[0].trim();
            String cuerpo = partes[1].trim();

            String[] alternativas = cuerpo.split("\\|");
            for (String alternativa : alternativas) {
                alternativa = alternativa.trim();
                List<String> produccionLista = new ArrayList<>();

                if (alternativa.equals("e")) {
                    produccionLista.add("e");
                    terminalesOrdenadas.add("e");
                } else {
                    boolean dentroComillas = false;
                    StringBuilder buffer = new StringBuilder();

                    for (int i = 0; i < alternativa.length(); i++) {
                        char c = alternativa.charAt(i);

                        if (!dentroComillas && Character.isWhitespace(c)) {
                            continue;
                        }

                        if (c == '\'') {
                            dentroComillas = !dentroComillas;
                            if (!dentroComillas) {
                                String term = buffer.toString();
                                buffer.setLength(0);
                                if (term.isEmpty()) {
                                    mostrarError("Error: Terminal vacio entre comillas.");
                                    return;
                                }
                                if (term.equals("e")) {
                                    mostrarError("Error: 'e' es palabra reservada para epsilon.");
                                    return;
                                }
                                terminalesOrdenadas.add(term);
                                produccionLista.add("'" + term + "'");
                            }
                        } else if (dentroComillas) {
                            buffer.append(c);
                        } else if ("+*()".indexOf(c) >= 0) {
                            String t = String.valueOf(c);
                            terminalesOrdenadas.add(t);
                            produccionLista.add(t);
                        } else {
                            String matchedVar = null;
                            for (String var : varsLHS) {
                                int len = var.length();
                                if (i + len <= alternativa.length()
                                        && alternativa.substring(i, i + len).equals(var)) {
                                    if (matchedVar == null || var.length() > matchedVar.length()) {
                                        matchedVar = var;
                                    }
                                }
                            }
                            if (matchedVar == null) {
                                mostrarError("Error: simbolo '" + c
                                        + "' no es terminal reconocido ni variable definida.");
                                return;
                            }
                            produccionLista.add(matchedVar);
                            i += matchedVar.length() - 1;
                        }
                    }

                    if (dentroComillas) {
                        mostrarError("Error: Comillas sin cerrar en la produccion.");
                        return;
                    }
                }

                producciones.add(new Produccion(variable, produccionLista));
            }
        }

        // paso 3: Actualizar colecciones globales
        variables.addAll(varsLHS);
        terminales.addAll(terminalesOrdenadas);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(null, mensaje, "Error de gramatica",
                                      JOptionPane.ERROR_MESSAGE);
    }

    public List<String> getVariables() {
        return variables;
    }

    public List<String> getTerminales() {
        return terminales;
    }

    public List<Produccion> getProducciones() {
        return producciones;
    }

    public List<String> generarMatriz() {
        List<String> matriz = new ArrayList<>();
        for (Produccion prod : producciones) {
            StringBuilder sb = new StringBuilder(prod.getVariable() + " → ");
            if (!prod.getProduccion().isEmpty()) {
                for (String c : prod.getProduccion()) {
                    sb.append(c).append(" ");
                }
            } else {
                sb.append("e");
            }
            matriz.add(sb.toString().trim());
        }
        return matriz;
    }

    public String formatearGramatica(List<Produccion> prods) {
        StringBuilder sb = new StringBuilder();
        for (Produccion p : prods) {
            sb.append(p.getVariable())
              .append(':')
              .append(String.join(" ", p.getProduccion()))
              .append("\n");
        }
        return sb.toString();
    }
}
