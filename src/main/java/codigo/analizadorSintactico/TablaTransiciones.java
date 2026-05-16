package codigo.analizadorSintactico;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

class TablaTransiciones {

    ObjectMapper mapper = new ObjectMapper();

    private Map<String, Map<String, String>> data;

    public TablaTransiciones() {

        data = new HashMap<>();

        try {

            List<Map<String, String>> json = mapper.readValue(
                    new File("src/main/java/codigo/analizadorSintactico/TablaTransiciones.json"),
                    new TypeReference<List<Map<String, String>>>() {
                    });

            for (Map<String, String> fila : json) {

                String estado = fila.get("");

                for (Map.Entry<String, String> entry : fila.entrySet()) {

                    String simbolo = entry.getKey();
                    String destino = entry.getValue();

                    if (simbolo.equals("") || destino == null || destino.isEmpty()) {
                        continue;
                    }

                    this.insert(estado, simbolo, destino);
                }
            }
                  System.out.println("Estados cargados: " + data.size());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Inserta una transición
    public void insert(String estado, String simbolo, String destino) {

        data.putIfAbsent(estado, new HashMap<>());

        data.get(estado).put(simbolo, destino);
    }

    // Obtener la transición
    public String getTransition(String estado, String simbolo) {

        if (!data.containsKey(estado)) {
            return null;
        }

        return data.get(estado).get(simbolo);
    }

    // Obtener todas las transiciones de un estado
    public Map<String, String> getEstado(String estado) {
        return data.getOrDefault(estado, Collections.emptyMap());
    }

    // Imprimir toda la tabla
    public void imprimirTabla() {

        for (Map.Entry<String, Map<String, String>> estadoEntry : data.entrySet()) {

            String estado = estadoEntry.getKey();

            System.out.println("Estado: " + estado);

            Map<String, String> transiciones = estadoEntry.getValue();

            for (Map.Entry<String, String> transicion : transiciones.entrySet()) {

                String simbolo = transicion.getKey();
                String destino = transicion.getValue();

                System.out.println(
                        "   " + simbolo + " → " + destino);
            }

            System.out.println();
        }
    }

    // Prueba de
    public static void main(String[] args) {

        TablaTransiciones tabla = new TablaTransiciones();

        tabla.imprimirTabla();

        String resultado = tabla.getTransition("q0", "INICIO");

        System.out.println("Transición(q0, INICIO) = " + resultado);
    }

}