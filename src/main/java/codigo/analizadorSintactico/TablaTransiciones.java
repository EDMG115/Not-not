package codigo.analizadorSintactico;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

class TablaTransiciones {

    private final Map<String, Map<String, String>> data = new HashMap<>();

    public TablaTransiciones() {
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream in = abrirRecursoTabla()) {
            List<Map<String, Object>> json = mapper.readValue(
                    in,
                    new TypeReference<List<Map<String, Object>>>() {
                    });

            for (Map<String, Object> fila : json) {
                String estado = String.valueOf(fila.get(""));
                for (Map.Entry<String, Object> entry : fila.entrySet()) {
                    String simbolo = entry.getKey();
                    if (simbolo.isEmpty()) {
                        continue;
                    }
                    Object destino = entry.getValue();
                    if (destino == null) {
                        continue;
                    }
                    String destinoStr = String.valueOf(destino).trim();
                    if (destinoStr.isEmpty()) {
                        continue;
                    }
                    insert(estado, simbolo, destinoStr);
                }
            }
            System.out.println("Estados cargados: " + data.size());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private InputStream abrirRecursoTabla() throws IOException {
        InputStream enClasspath = TablaTransiciones.class.getResourceAsStream("TablaTransiciones.json");
        if (enClasspath != null) {
            return enClasspath;
        }
        File enProyecto = new File("src/main/java/codigo/analizadorSintactico/TablaTransiciones.json");
        if (enProyecto.isFile()) {
            return new FileInputStream(enProyecto);
        }
        throw new IOException("No se encontró TablaTransiciones.json");
    }

    public void insert(String estado, String simbolo, String destino) {
        data.putIfAbsent(estado, new HashMap<>());
        data.get(estado).put(simbolo, destino);
    }

    public String getTransition(String estado, String simbolo) {
        if (!data.containsKey(estado)) {
            return null;
        }
        return data.get(estado).get(simbolo);
    }

    public Map<String, String> getEstado(String estado) {
        return data.getOrDefault(estado, Collections.emptyMap());
    }

    public void imprimirTabla() {
        for (Map.Entry<String, Map<String, String>> estadoEntry : data.entrySet()) {
            System.out.println("Estado: " + estadoEntry.getKey());
            for (Map.Entry<String, String> transicion : estadoEntry.getValue().entrySet()) {
                System.out.println("   " + transicion.getKey() + " → " + transicion.getValue());
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        TablaTransiciones tabla = new TablaTransiciones();
        tabla.imprimirTabla();
        System.out.println("Transición(q0, INICIO) = " + tabla.getTransition("q0", "INICIO"));
    }
}
