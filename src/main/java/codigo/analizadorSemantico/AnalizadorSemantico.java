package codigo.analizadorSemantico;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.*;

public class AnalizadorSemantico {

    public static List<Produccion> producciones = new ArrayList<>();

    public AnalizadorSemantico() {
        try {
            ObjectMapper mapper = new ObjectMapper();

            // Map<String, List<List<String>>>
            Map<String, List<List<String>>> gramatica = mapper.readValue(
                    new File("src/main/java/codigo/analizadorSemantico/Gramatica.json"),
                    new TypeReference<Map<String, List<List<String>>>>() {
                    });

            int contadorAccion = 0;

            for (Map.Entry<String, List<List<String>>> entry : gramatica.entrySet()) {

                String izquierda = entry.getKey();

                for (List<String> produccionDerecha : entry.getValue()) {

                    List<String> derecha;

                    derecha = produccionDerecha;

                    int accion = contadorAccion++;

                    producciones.add(new Produccion(izquierda, derecha, accion));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void accion(int num) {
        System.out.println("Ejecutando acción: " + num);
    }

    public Produccion getProduccion(int numProduccion) {
        return producciones.get(numProduccion);
    }

    public class Produccion {
        String izquierda;
        List<String> derecha;
        int accion;

        public Produccion(String izquierda, List<String> derecha, int accion) {
            this.izquierda = izquierda;
            this.derecha = derecha;
            this.accion = accion;
        }

        public String getIzquierda() {
            return this.izquierda;
        }

        public List<String> getDerecha() {
            return this.derecha;
        }

        public String popDerecha() {
            if (derecha.isEmpty()) {
                return null;
            }

            return derecha.remove(derecha.size() - 1);
        }

        public int getAccion(){
            return this.accion;
        }
        
        @Override
        public String toString() {
            return izquierda + " -> " + derecha + " { accion(" + accion + ")}";
        }
    }
    
    public boolean callAccion(){
        return true;
    }
    
    
    public class TablaSimbolos {

    private Map<String, String> tabla = new HashMap<>();

    public void insertar(String id, String tipo) {
        tabla.put(id, tipo);
    }

    public String buscar(String id) {
        return tabla.get(id);
    }

    public TablaSimbolos unir(TablaSimbolos otra) {
        TablaSimbolos nueva = new TablaSimbolos();
        nueva.tabla.putAll(this.tabla);
        nueva.tabla.putAll(otra.tabla);
        return nueva;
    }
    /*
     * // Codigo de prueba
     * public static void main(String[] args) {
     * AnalizadorSemantico a = new AnalizadorSemantico();
     * 
     * // Imprimir para verificar
     * for (Produccion p : producciones) {
     * System.out.println(p);
     * }
     * }
     */
}



