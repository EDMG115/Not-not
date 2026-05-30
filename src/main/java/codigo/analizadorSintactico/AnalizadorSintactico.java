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

    // "METODO" | "COND" | "NINGUNO"
    private Stack<String> bloquesConAmbito = new Stack<>();

    private String resultadoFinal = "";
    private boolean error;
    private GestorErrores gestor;

    public static class PasoComprobacion {
        public final String pila;
        public final String entrada;
        public final String accion;

        public PasoComprobacion(String pila, String entrada, String accion) {
            this.pila = pila;
            this.entrada = entrada;
            this.accion = accion;
        }
    }

    private final List<PasoComprobacion> pasos = new ArrayList<>();

    public List<PasoComprobacion> getPasos() {
        return pasos;
    }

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

    private String pilaAString() {
        StringBuilder sb = new StringBuilder();

        for (String s : pila) {

            if (sb.length() > 0)
                sb.append(" ");

            if (s.matches("^q\\d+$")) {
                sb.append(s.substring(1)); // quitar la q
            } else {
                sb.append(s);
            }
        }

        return sb.toString();
    }

    private String entradaAString() {
        StringBuilder sb = new StringBuilder();
        for (int i = pos; i < tokens.size(); i++) {
            Token t = tokens.get(i);
            sb.append(tokenATerminal(t));
            sb.append(" ");
        }
        sb.append("$");
        return sb.toString().trim();
    }

    private void registrarPaso(String accion) {
        pasos.add(new PasoComprobacion(pilaAString(), entradaAString(), accion));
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
/* 
        System.out.println("----------------");
        System.out.println("PRODUCCION: " + p.getIzquierda() + " -> " + p.getDerecha());
        System.out.println("LONGITUD: " + longitudDerecha);
        System.out.println("PILA SINTACTICA: " + pila);
        System.out.println("PILA SEMANTICA SIZE: " + pilaSemantica.size());
*/
        Atributos[] atributosHijos = new Atributos[longitudDerecha];
        for (int i = longitudDerecha - 1; i >= 0; i--) {
            atributosHijos[i] = pilaSemantica.isEmpty()
                    ? new Atributos()
                    : pilaSemantica.pop();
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
        if (atributoPadre == null)
            atributoPadre = new Atributos();
        pilaSemantica.push(atributoPadre);

        if (pila.isEmpty()) {
            System.out.println("ERROR: PILA VACIA DESPUES DE REDUCCION");
            return false;
        }

        String estadoAnterior = pila.peek();
        pila.push(p.getIzquierda());

        String gotoResult = tablaTransiciones.getTransition(estadoAnterior, p.getIzquierda());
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

        // Detectar el tipo de bloque ANTES de empujar a la pila
        String previo = simboloPrevio();
        boolean abreMetodo    = "{".equals(terminal) && ")".equals(previo);
        boolean abreCondicion = "{".equals(terminal) && "]".equals(previo);
        boolean abreSino      = "{".equals(terminal) && "SINO".equals(previo);

        // Detectar apertura de un nuevo D (condicional) cuando se desplaza DONDE
        if ("DONDE".equals(terminal) && semantica != null) {
            semantica.iniciarCondicional();
        }

        pila.push(terminal);
        pila.push(nuevoEstado);
        pilaSemantica.push(new Atributos(tokenActual));

        estado = nuevoEstado;

        if (semantica != null) {
            if ("{".equals(terminal)) {
                if (abreMetodo) {
                    semantica.entrarAmbito();
                    bloquesConAmbito.push("METODO");
                } else if (abreCondicion) {
                    // La pila semántica tiene: ... [attrs de P] [attr de [] [attr de P] [attr de ]]
                    // P está 3 posiciones atrás del tope (tope=], -1=[, -2=P evaluado, pero
                    // en realidad necesitamos buscar el bool más reciente)
                    Atributos condAttr = buscarUltimoBool();
                    boolean cond = (condAttr != null && condAttr.valorEvaluado instanceof Boolean)
                            ? (Boolean) condAttr.valorEvaluado
                            : false;
                    semantica.iniciarRamificacion(cond);
                    bloquesConAmbito.push("COND");
                } else if (abreSino) {
                    semantica.iniciarRamificacionSino();
                    bloquesConAmbito.push("COND");
                } else {
                    bloquesConAmbito.push("NINGUNO");
                }
            } else if ("}".equals(terminal)) {
                String tipo = bloquesConAmbito.isEmpty() ? "NINGUNO" : bloquesConAmbito.pop();
                if ("METODO".equals(tipo)) {
                    semantica.salirAmbito();
                } else if ("COND".equals(tipo)) {
                    semantica.cerrarRamificacion();
                }
            }
        }

        if (consumirEntrada)
            pos++;

        return true;
    }

    private String simboloPrevio() {
        if (pila.size() < 2)
            return "";
        return pila.get(pila.size() - 2);
    }

    public boolean analizar() {
        error = false;
        pasos.clear();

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

            if (gestor != null && gestor.hayErrores()) {
                error = true;
                break;
            }

            Token tokenActual = (pos < tokens.size()) ? tokens.get(pos) : tokenEOF;
            String terminal = tokenATerminal(tokenActual);

            String resultado = tablaTransiciones.getTransition(estado, terminal);

            if (resultado == null || resultado.isEmpty()) {

                String epsilonAccion = tablaTransiciones.getTransition(estado, EPSILON);
                if (epsilonAccion != null && !epsilonAccion.isEmpty()) {
                    epsilonAccion = epsilonAccion.toLowerCase();
                    if (epsilonAccion.matches("^d\\d+$")) {
                        int numEstado = Integer.parseInt(epsilonAccion.substring(1));
                        registrarPaso("D" + numEstado + " (ε)");
                        estado = normalizarEstado(epsilonAccion.substring(1));
                        continue;
                    } else if (epsilonAccion.matches("^r\\d+$")) {
                        int numeroEnTabla = Integer.parseInt(epsilonAccion.substring(1));
                        registrarPaso("R" + numeroEnTabla + " (ε)");
                        if (!ejecutarReduccion(numeroEnTabla)) {
                            error = true;
                            break;
                        }
                        continue;
                    }
                }

                registrarPaso("ERROR");
                error = true;
                reportarTokenInesperado(tokenActual, terminal);
                System.out.println("ERROR EN ESTADO: " + estado);
                System.out.println("TOKEN ACTUAL: " + terminal);
                break;
            }

            resultado = resultado.toLowerCase();

            if (resultado.matches("^d\\d+$")) {
                int numEstado = Integer.parseInt(resultado.substring(1));
                registrarPaso("D" + numEstado);
                if (!ejecutarDesplazamiento(resultado, tokenActual, terminal, true)) {
                    error = true;
                    break;
                }

            } else if (resultado.matches("^r\\d+$")) {
                int numeroEnTabla = Integer.parseInt(resultado.substring(1));
                registrarPaso("R" + numeroEnTabla);
                if (!ejecutarReduccion(numeroEnTabla)) {
                    error = true;
                    break;
                }

            } else if (resultado.equals("ok")) {
                registrarPaso("OK");
                break;

            } else {
                registrarPaso("ERROR");
                error = true;
                break;
            }
        }

        resultadoFinal = error ? "Error" : (pilaSemantica.isEmpty() ? "" : pilaSemantica.peek().toString());
        return error;
    }

    private void reportarTokenInesperado(Token tokenActual, String terminal) {
        if (gestor == null)
            return;

        List<String> esperados = tablaTransiciones.getTerminalesEsperados(estado);
        String esperadosStr = esperados.isEmpty() ? "" : String.join(", ", esperados);

        if ("$".equals(terminal)) {
            gestor.reportar(CatalogoErrores.finInesperado(tokenActual.linea, tokenActual.columna));
        } else {
            gestor.reportar(CatalogoErrores.tokenInesperado(
                    tokenActual.valor, esperadosStr,
                    tokenActual.linea, tokenActual.columna));
        }
    }

    public String getpila() {
        StringBuilder aux = new StringBuilder(" ");
        for (String s : pila)
            aux.append(s);
        return aux.toString();
    }

    public String getpilaSemantica() {
        return resultadoFinal;
    }

    public List<String> getMensajes() {
        return semantica.acciones.getListaMensajes();
    }

    private Atributos buscarUltimoBool() {
    for (int i = pilaSemantica.size() - 1; i >= 0; i--) {
        Atributos a = pilaSemantica.get(i);
        if ("bool".equals(a.tipo) && a.valorEvaluado instanceof Boolean) {
            return a;
        }
    }
    return null;
}
}