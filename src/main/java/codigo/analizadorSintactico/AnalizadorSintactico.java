package codigo.analizadorSintactico;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import codigo.analizadorLexico.AnalizadorLexico.Token;
import codigo.analizadorSemantico.AnalizadorSemantico;
import codigo.analizadorSemantico.Atributos;
import codigo.errores.CatalogoErrores;
import codigo.errores.GestorErrores;

public class AnalizadorSintactico {

    private static final String EPSILON = "\u03b5";

    private final ArrayList<Token> tokens;
    private int pos;
    private AnalizadorSemantico semantica;
    TablaTransiciones tablaTransiciones = new TablaTransiciones();
    private String estado;

    private Stack<String> pila = new Stack<>();
    private Stack<Atributos> pilaSemantica = new Stack<>();

    // Por cada '{' abierto guardamos si creó un ámbito (true = bloque de método).
    // Permite emparejar el '}' correcto para cerrar solo los ámbitos de método.
    private Stack<Boolean> bloquesConAmbito = new Stack<>();

    private String resultadoFinal = "";
    private boolean error;
    private GestorErrores gestor;

    public AnalizadorSintactico(
            ArrayList<Token> tokens,
            AnalizadorSemantico semantica) {

        this.tokens = tokens;
        this.semantica = semantica;
    }

    public void setGestor(GestorErrores gestor) {
        this.gestor = gestor;
        if (semantica != null) {
            semantica.setGestor(gestor);
        }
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

        System.out.println("----------------");
        System.out.println("PRODUCCION: " + p.getIzquierda() + " -> " + p.getDerecha());

        System.out.println("LONGITUD: " + longitudDerecha);

        System.out.println("PILA SINTACTICA: " + pila);

        System.out.println("PILA SEMANTICA SIZE: " + pilaSemantica.size());

        Atributos[] atributosHijos = new Atributos[longitudDerecha];
        for (int i = longitudDerecha - 1; i >= 0; i--) {

            if (!pilaSemantica.isEmpty()) {
                atributosHijos[i] = pilaSemantica.pop();
            } else {
                atributosHijos[i] = new Atributos();
            }
        }

        int elementosADesapilar = longitudDerecha * 2;

        if (pila.size() < elementosADesapilar) {
            System.out.println("ERROR: PILA SINTACTICA INSUFICIENTE");
            return false;
        }

        for (int i = 0; i < elementosADesapilar; i++) {
            pila.pop();
        }

        Atributos atributoPadre = semantica.ejecutarAccion(p.getAccion(), atributosHijos);

        if (atributoPadre == null) {
            atributoPadre = new Atributos();
        }

        pilaSemantica.push(atributoPadre);

        if (pila.isEmpty()) {
            System.out.println("ERROR: PILA VACIA DESPUES DE REDUCCION");

            return false;
        }

        String estadoAnterior = pila.peek();

        pila.push(p.getIzquierda());

        String gotoResult = tablaTransiciones.getTransition(
                estadoAnterior,
                p.getIzquierda());

        if (gotoResult == null || gotoResult.isEmpty()) {

            System.out.println("ERROR GOTO: " + estadoAnterior + " + " + p.getIzquierda());

            return false;
        }

        gotoResult = normalizarEstado(gotoResult);
        pila.push(gotoResult);
        estado = gotoResult;

        return true;
    }

    private boolean ejecutarDesplazamiento(String accion, Token tokenActual, String terminal, boolean consumirEntrada) {

        String nuevoEstado = normalizarEstado(accion.substring(1));

        // Ámbito de función: solo el cuerpo de un MÉTODO crea un ámbito local.
        // El '{' de un método siempre llega justo después de ')'; los '{' de
        // INICIO, INCLUYE y DONDE/ENCASO/SINO vienen tras otros símbolos, así que
        // sus variables comparten el ámbito del método (visibles en SEND, etc.).
        boolean abreMetodo = "{".equals(terminal) && ")".equals(simboloPrevio());

        pila.push(terminal);
        pila.push(nuevoEstado);
        pilaSemantica.push(new Atributos(tokenActual));

        estado = nuevoEstado;

        if (semantica != null) {
            if ("{".equals(terminal)) {
                if (abreMetodo) {
                    semantica.entrarAmbito();
                }
                bloquesConAmbito.push(abreMetodo);
            } else if ("}".equals(terminal)) {
                boolean teniaAmbito = !bloquesConAmbito.isEmpty() && bloquesConAmbito.pop();
                if (teniaAmbito) {
                    semantica.salirAmbito();
                }
            }
        }

        if (consumirEntrada) {
            pos++;
        }

        return true;
    }

    // Último símbolo de la gramática apilado (el tope de la pila es el estado).
    private String simboloPrevio() {
        if (pila.size() < 2) {
            return "";
        }
        return pila.get(pila.size() - 2);
    }

    public boolean analizar() {
        error = false;

        pos = 0;
        pila.clear();
        pilaSemantica.clear();
        bloquesConAmbito.clear();
        pila.push("$");
        pila.push("q0");
        pilaSemantica.push(new Atributos());

        estado = "q0";

        Token tokenEOF = new Token("OK", "$", 0, 1, 0, 0);

        while (true) {

            // Si una acción semántica ya reportó un error, detenemos: el código
            // se rompió y lo que sigue suele ser ruido en cascada.
            if (gestor != null && gestor.hayErrores()) {
                error = true;
                break;
            }

            Token tokenActual = (pos < tokens.size())
                    ? tokens.get(pos)
                    : tokenEOF;

            String terminal = tokenATerminal(tokenActual);

            String resultado = tablaTransiciones.getTransition(
                    estado,
                    terminal);

            if (resultado == null || resultado.isEmpty()) {

                // Fallback epsilon: si el estado tiene transición por ε, aplicarla
                // sin consumir entrada ni tocar las pilas (el reduce ε -> [] opera sobre
                // el estado anterior que ya está en pila, no sobre un ε empujado).
                String epsilonAccion = tablaTransiciones.getTransition(estado, EPSILON);
                if (epsilonAccion != null && !epsilonAccion.isEmpty()) {
                    epsilonAccion = epsilonAccion.toLowerCase();
                    if (epsilonAccion.matches("^d\\d+$")) {
                        estado = normalizarEstado(epsilonAccion.substring(1));
                        continue;
                    } else if (epsilonAccion.matches("^r\\d+$")) {
                        int numeroEnTabla = Integer.parseInt(epsilonAccion.substring(1));
                        if (!ejecutarReduccion(numeroEnTabla)) {
                            error = true;
                            break;
                        }
                        continue;
                    }
                }

                error = true;
                reportarTokenInesperado(tokenActual, terminal);

                System.out.println("ERROR EN ESTADO: " + estado);
                System.out.println("TOKEN ACTUAL: " + terminal);

                // Detener en el primer error: no seguimos analizando porque el
                // código ya se rompió y los demás errores serían en cascada.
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
            resultadoFinal = "Error";
        }

        return error;
    }

    private void reportarTokenInesperado(Token tokenActual, String terminal) {
        if (gestor == null) return;

        List<String> esperados = tablaTransiciones.getTerminalesEsperados(estado);
        String esperadosStr = esperados.isEmpty() ? "" : String.join(", ", esperados);

        if ("$".equals(terminal)) {
            gestor.reportar(CatalogoErrores.finInesperado(
                    tokenActual.linea, tokenActual.columna));
        } else {
            gestor.reportar(CatalogoErrores.tokenInesperado(
                    tokenActual.valor, esperadosStr,
                    tokenActual.linea, tokenActual.columna));
        }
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