package codigo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import codigo.analizadorSemantico.Atributos;

/**
 *
 * @author edwin
 */

;

public class TablaSimbolos {

    private final Stack<HashMap<String, Simbolo>> pilaAmbitos = new Stack<>();
    public TablaSimbolos padre; // Enlace al ámbito superior (para herencia de TS)

    public TablaSimbolos() {
        this.padre = null;
        entrarBloque();
    }

    public TablaSimbolos(TablaSimbolos padre) {
        this.padre = padre;
        entrarBloque();
    }

    public void entrarBloque() {
        pilaAmbitos.push(new HashMap<>());
    }

    public void salirBloque() {
        if (pilaAmbitos.size() > 1) {
            pilaAmbitos.pop();
        } else {
            System.err.println("Error interno: Intento de salir del ámbito global.");
        }
    }

    // Fusiona el scope más interno en su padre (usado para ramas condicionales activas).
    public void fusionarEnPadre() {
        if (pilaAmbitos.size() <= 1) return;
        HashMap<String, Simbolo> hijo = pilaAmbitos.pop();
        HashMap<String, Simbolo> padre = pilaAmbitos.peek();
        for (Map.Entry<String, Simbolo> e : hijo.entrySet()) {
            padre.put(e.getKey(), e.getValue());
        }
    }

    public boolean insertar(String nombre, String tipo, String rol, int linea, int columna) {
        HashMap<String, Simbolo> ambitoActual = pilaAmbitos.peek();
        if (ambitoActual.containsKey(nombre)) {
            return false;
        }

        Simbolo nuevoSimbolo = new Simbolo(
                nombre, tipo, null, rol, null, null, null, linea, columna, false);
        ambitoActual.put(nombre, nuevoSimbolo);
        return true;
    }

    public boolean insertarMetodo(String nombre, List<String> params, List<String> paramNombres,
                                   String ret_tipo, int linea, int columna) {
        HashMap<String, Simbolo> ambitoActual = pilaAmbitos.peek();
        if (ambitoActual.containsKey(nombre)) {
            return false;
        }

        Simbolo nuevoSimbolo = new Simbolo(
                nombre, null, null, "metodo", params, paramNombres, ret_tipo, linea, columna, false);
        ambitoActual.put(nombre, nuevoSimbolo);
        return true;
    }

    public Simbolo buscar(String nombre) {
        // Buscar desde el ámbito más interno al más externo en esta tabla
        for (int i = pilaAmbitos.size() - 1; i >= 0; i--) {
            HashMap<String, Simbolo> ambito = pilaAmbitos.get(i);
            if (ambito.containsKey(nombre)) {
                return ambito.get(nombre);
            }
        }
        
        // Si no está, buscar en la tabla padre (si existe)
        if (padre != null) {
            return padre.buscar(nombre);
        }
        
        return null;
    }

    public Simbolo buscarEnAmbitoActual(String nombre) {
        return pilaAmbitos.peek().get(nombre);
    }

    public boolean actualizarValor(String nombre, Object nuevoValor) {
        Simbolo sim = buscar(nombre);
        if (sim != null) {
            sim.valor = nuevoValor;
            sim.inicializada = true;
            return true;
        }
        return false;
    }

    public static class Simbolo {
        public String nombre;
        public String tipo;      // variables
        public Object valor;
        public String rol;       // variable o metodo
        public List<String> params; // metodos
        public List<String> paramNombres; // nombres de los parámetros formales
        public String ret_tipo;  // metodos
        public Object valorRetorno; // valor calculado en el SEND del método
        public int linea;
        public int columna;
        public boolean inicializada;
        public Atributos nodoRetorno;

        public Simbolo(String nombre, String tipo, Object valor, String rol,
                       List<String> params, List<String> paramNombres, String ret_tipo,
                       int linea, int columna, boolean inicializada) {
            this.nombre = nombre;
            this.tipo = tipo;
            this.valor = valor;
            this.rol = rol;
            this.params = params;
            this.paramNombres = paramNombres;
            this.ret_tipo = ret_tipo;
            this.linea = linea;
            this.columna = columna;
            this.inicializada = inicializada;
        }
    }
}