package codigo.analizadorSintactico;

import java.util.ArrayList;
import java.util.Stack;

import codigo.analizadorLexico.AnalizadorLexico.Token;
import codigo.analizadorSemantico.AnalizadorSemantico;
import codigo.analizadorSemantico.Atributos;

public class AnalizadorSintactico {

    private final ArrayList<Token> tokens;
    private int pos;
    private AnalizadorSemantico semantica;
    TablaTransiciones tablaTransiciones = new TablaTransiciones();
    private String estado;

    // Pilas
    private Stack<String> pila = new Stack<>();
    private Stack<Atributos> pilaSemantica = new Stack<>();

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
            case "PALABRA_RESERVADA":
                return t.valor;
            case "OPERADOR":
                return t.valor;
            case "DELIMITADOR":
                return t.valor;
            case "ASIGNACION":
                return ":";
            case "OK":
                return "$";
            default:
                return t.tipo;
        }
    }

    public boolean analizar() {
        boolean error = false;

        pos = 0;
        pila.clear();
        pilaSemantica.clear();
        pila.push("$");
        pila.push("0");
        estado = "0";

        Token tokenEOF = new Token("EOF", "$", 0, 1, 0, 0);

        while (true) {

            Token tokenActual = (pos < tokens.size()) ? tokens.get(pos) : tokenEOF;
            String terminal = tokenATerminal(tokenActual);

            String resultado = tablaTransiciones.getTransition(estado, terminal);

            if (resultado == null || resultado.isEmpty()) {
                error = true;
                // ERRORALBERTO
                break;
            }

            resultado = resultado.toLowerCase();

            if (resultado.matches("^d\\d+$")) {

                String nuevoEstado = resultado.substring(1);

                pila.push(terminal);
                pila.push(nuevoEstado);

                pilaSemantica.push(new Atributos(tokenActual));

                estado = nuevoEstado;
                pos++;

            } else if (resultado.matches("^r\\d+$")) {
           
                // Reduccion
                int numProduccion = Integer.parseInt(resultado.substring(1));
                AnalizadorSemantico.Produccion p = semantica.getProduccion(numProduccion);

                boolean esEpsilon = p.getDerecha().size() == 1 && p.getDerecha().get(0).equals("Ɛ");

                int longitudDerecha = esEpsilon ? 0 : p.getDerecha().size();

                Atributos[] atributosHijos = new Atributos[longitudDerecha];
                for (int i = longitudDerecha - 1; i >= 0; i--) {
                    atributosHijos[i] = pilaSemantica.pop();
                }

                // Desapilar dos (símbolo, estado) de la pila sintactica
                int elementosADesapilar = longitudDerecha * 2;
                for (int i = 0; i < elementosADesapilar; i++) {
                    pila.pop();
                }

                // Ejecutar la accion semantica
                Atributos atributoPadre = semantica.ejecutarAccion(p.getAccion(), atributosHijos);
                pilaSemantica.push(atributoPadre);

                // El tope de la pila ahora es el estado anterior a la reduccion
                String estadoAnterior = pila.peek();
                pila.push(p.getIzquierda());

                // Consultar el estado que sigue
                String gotoResult = tablaTransiciones.getTransition(estadoAnterior, p.getIzquierda());

                if (gotoResult == null || gotoResult.isEmpty()) {
                    error = true;
                    // ERRORALBERTO
                    break;
                }

                pila.push(gotoResult);
                estado = gotoResult;

            } else if (resultado.equals("ok")) {
                // Aceptacion, haber que le ponemos aqui.
                break;

            } else {
                error = true;
                // ERRORALBERTO
                break;
            }
        }

        return error;
    }
}