/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package codigo;

import java.util.HashMap;
import java.util.Stack;

/**
 *
 * @author edwin
 */

public class TablaSimbolos {

    private final Stack<HashMap<String, Simbolo>> pilaAmbitos = new Stack<>();

    public TablaSimbolos() {
        entrarBloque();
    }

    public void entrarBloque() {
        pilaAmbitos.push(new HashMap<>());
    }

    public void salirBloque() {
        if (pilaAmbitos.size() > 1) {
            pilaAmbitos.pop(); 
        } else {
            //ERRORALBERTO
        }
    }

    private final HashMap<String, Simbolo> tabla = new HashMap<>();

    public boolean insertar(String nombre, String tipo, String rol, int linea, int columna) {
        if (tabla.containsKey(nombre)) {
            return false; 
        }
        
        Simbolo nuevoSimbolo = new Simbolo(nombre, tipo, null, rol, linea, columna, false);
        tabla.put(nombre, nuevoSimbolo);
        return true;
    }

    public Simbolo buscar(String nombre) {
        return tabla.get(nombre);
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
        public String tipo;       
        public Object valor;      
        public String rol;        
        
        public int linea;         
        public int columna;       
        public boolean inicializada;

        public Simbolo(String nombre, String tipo, Object valor, String rol, int linea, int columna, boolean inicializada) {
            this.nombre = nombre;
            this.tipo = tipo; // Int, String.
            this.valor = valor;
            this.rol = rol; // Metodo, variable, etc.
            this.linea = linea;
            this.columna = columna;
            this.inicializada = inicializada;
        }

        @Override
        public String toString() {
            return String.format("Simbolo[Nombre: %s, Tipo: %s, Rol: %s, Valor: %s, Inicializada: %b, Ubicación: Línea %d, Col %d]", nombre, tipo, valor, rol, inicializada, linea, columna);
        }
    }
}