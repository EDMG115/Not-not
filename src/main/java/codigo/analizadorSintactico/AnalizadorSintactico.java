package codigo.analizadorSintactico;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import codigo.analizadorLexico.AnalizadorLexico.Token;
import codigo.analizadorSemantico.AnalizadorSemantico;
import codigo.analizadorSemantico.Atributos;

public class AnalizadorSintactico {

    private static final String EPSILON = "\u03b5";

    private final ArrayList<Token> tokens;
    private int pos;
    private AnalizadorSemantico semantica;
    TablaTransiciones tablaTransiciones = new TablaTransiciones();
    private String estado;

    private Stack<String> pila = new Stack<>();
    private Stack<Atributos> pilaSemantica = new Stack<>();

    private String resultadoFinal = "";
    private boolean error;

    public AnalizadorSintactico(ArrayList<Token> tokens, AnalizadorSemantico semantica) {
        this.tokens = tokens;
        this.semantica = semantica;
    }

    private String tokenATerminal(Token t) {
        switch (t.tipo) {
            case "NUMERO":
                return "num";
            case "STRING":
                return "cad";
            case "BOOLEANO":
                return "bool";
            case "NULO":
                return "null";
            case "VARIABLE":
                return "id";
            case "METODO":
                return "id";
            case "OK":
                return "$";
            default:
                return t.valor;
        }
    }

    private static String normalizarEstado(String estadoDestino) {
        if (estadoDestino.matches("^\\d+$")) {
            return "q" + estadoDestino;
        }
        return estadoDestino;
    }

    private boolean ejecutarReduccion(int numeroEnTabla) {
        int numProduccion = numeroEnTabla - 1;
        AnalizadorSemantico.Produccion p = semantica.getProduccion(numProduccion);

        int longitudDerecha = p.getDerecha().size();

        Atributos[] atributosHijos = new Atributos[longitudDerecha];
        for (int i = longitudDerecha - 1; i >= 0; i--) {
            atributosHijos[i] = pilaSemantica.pop();
        }

        int elementosADesapilar = longitudDerecha * 2;
        for (int i = 0; i < elementosADesapilar; i++) {
            pila.pop();
        }

        Atributos atributoPadre = semantica.ejecutarAccion(p.getAccion(), atributosHijos);
        pilaSemantica.push(atributoPadre);

        String estadoAnterior = pila.peek();
        pila.push(p.getIzquierda());

        String gotoResult = tablaTransiciones.getTransition(estadoAnterior, p.getIzquierda());
        if (gotoResult == null || gotoResult.isEmpty()) {
            return false;
        }

        gotoResult = normalizarEstado(gotoResult);
        pila.push(gotoResult);
        estado = gotoResult;
        return true;
    }

    private boolean ejecutarDesplazamiento(String accion, Token tokenActual, String terminal, boolean consumirEntrada) {
        String nuevoEstado = normalizarEstado(accion.substring(1));
        pila.push(terminal);
        pila.push(nuevoEstado);
        pilaSemantica.push(new Atributos(tokenActual));
        estado = nuevoEstado;
        if (consumirEntrada) {
            pos++;
        }
        return true;
    }

    private boolean aplicarTransicionEpsilon() {
        String resultado = tablaTransiciones.getTransition(estado, EPSILON);
        if (resultado == null || resultado.isEmpty()) {
            return false;
        }
        resultado = resultado.toLowerCase();
        if (!resultado.matches("^d\\d+$")) {
            return false;
        }
        estado = normalizarEstado(resultado.substring(1));
        return true;
    }

    public boolean analizar() {
        error = false;

        pos = 0;
        pila.clear();
        pilaSemantica.clear();
        pila.push("$");
        pila.push("q0");
        estado = "q0";

        Token tokenEOF = new Token("OK", "$", 0, 1, 0, 0);

        while (true) {
            Token tokenActual = (pos < tokens.size()) ? tokens.get(pos) : tokenEOF;
            String terminal = tokenATerminal(tokenActual);

            String resultado = null;
            while (resultado == null || resultado.isEmpty()) {
                String accionDirecta = tablaTransiciones.getTransition(estado, terminal);
                if (accionDirecta != null && !accionDirecta.isEmpty()) {
                    resultado = accionDirecta;
                    break;
                }
                if (!aplicarTransicionEpsilon()) {
                    break;
                }
            }

            if (resultado == null || resultado.isEmpty()) {
                error = true;
                break;
            }

            resultado = resultado.toLowerCase();

            if (resultado.matches("^d\\d+$")) {
                if (!ejecutarDesplazamiento(resultado, tokenActual, terminal, true)) {
                    error = true;
                    break;
                }
            } else if (resultado.matches("^r\\d+$")) {
                int numeroEnTabla = Integer.parseInt(resultado.substring(1));
                if (!ejecutarReduccion(numeroEnTabla)) {
                    error = true;
                    break;
                }
            } else if (resultado.equals("ok")) {
                break;
            } else {
                error = true;
                break;
            }
        }

        if (!error) {
            if (!pilaSemantica.isEmpty()) {
                resultadoFinal = pilaSemantica.peek().toString();
            }
        } else {
            resultadoFinal = "Error sintáctico en token: "
                    + (pos < tokens.size() ? tokens.get(pos).valor + " (línea " + tokens.get(pos).linea + ")" : "fin de entrada");
        }

        return error;
    }

    public String getpila() {
        String aux = " ";
        for (int i = 0; i < pila.size(); i++) {
            aux = aux + pila.get(i);
        }
        return aux;
    }

    public String getpilaSemantica() {
        return resultadoFinal;
    }

    public List<String> getMensajes() {
        return semantica.acciones.getListaMensajes();
    }
}
