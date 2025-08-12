package compilador.model;


////CLASE DE PRODUCCION

//librerias
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Edwar
 */
public class Produccion {
    private String variable;          
    private List<String> produccion;  

    public Produccion(String variable, List<String> produccion) {
        this.variable   = variable;
        this.produccion = produccion;
    }

    public String getVariable() {
        return variable;
    }

    public List<String> getProduccion() {
        return produccion;
    }
}

