package codigo.analizadorSintactico;

import java.util.ArrayList;
import java.util.Stack;

import codigo.analizadorLexico.AnalizadorLexico.Token;
import codigo.analizadorSemantico.AnalizadorSemantico;
import codigo.analizadorSemantico.Atributos;
import java.util.*;

public class AnalizadorSintactico {

    private final ArrayList<Token> tokens;
    private int pos;
    private AnalizadorSemantico semantica;
    TablaTransiciones tablaTransiciones = new TablaTransiciones();
    private String estado;

    // Pilas
    private Stack<String> pila = new Stack<>();
    private Stack<Atributos> pilaSemantica = new Stack<>();

    private String resultadoFinal = "";

    public AnalizadorSintactico(ArrayList<Token> tokens, AnalizadorSemantico semantica) {
        this.tokens = tokens;
        this.semantica = semantica;
    }
//argumento String "entrada" removido: en ningun momento es usado.

    public boolean analizar() {
        boolean error = false;

        pos = 0;
        pila.clear();
        pilaSemantica.clear();
        pila.push("$");
        //estados con q para que se identifiquen en la tablA
        pila.push("q0");
        estado = "q0";

        while (true) {  // ← ya no depende del tamaño

            Token tokenActual;
            if (pos >= tokens.size()) {
                // Token artificial de fin de entrada
                tokenActual = new Token("EOF", "$", 0, 1, 0, 0);
            } else {
                tokenActual = tokens.get(pos);
            }

            // En el while de AnalizadorSintactico, ANTES del switch normal,
// intenta la reducción épsilon si la tabla la ofrece para el estado actual
            String tokenEpsilon = tablaTransiciones.getTransition(estado, "ε");
            // DEBUG épsilon
            // System.out.println("  Pila: " + pila);
            // System.out.println("  [epsilon check en " + estado + "] = " + epsilonCheck);
            if (tokenEpsilon != null && !tokenEpsilon.isEmpty() && tokenEpsilon.toLowerCase().matches("^r\\d+$")) {
                // Procesar como reducción sin consumir token
                String numeros = tokenEpsilon.toLowerCase().substring(1);
                AnalizadorSemantico.Produccion p = semantica.getProduccion(Integer.valueOf(numeros));
                // derecha.size() == 0, no se hace pop de nada
                Atributos atributoPadre = semantica.ejecutarAccion(p.getAccion(), new Atributos[0]);
                pilaSemantica.push(atributoPadre);
                String estadoAnterior = pila.peek();
                pila.push(p.getIzquierda());
                String gotoResult = tablaTransiciones.getTransition(estadoAnterior, p.getIzquierda());
                if (gotoResult == null || gotoResult.isEmpty()) {
                    error = true;
                    break;
                }
                if (gotoResult.matches("^\\d+$")) {
                    gotoResult = "q" + gotoResult;
                }
                pila.push(gotoResult);
                estado = gotoResult;
                continue; // no avanza pos, sigue el loop
            }

            String token;
            switch (tokenActual.tipo) {
                case "PALABRA_RESERVADA":
                    token = tokenActual.valor;
                    break;
                case "NUMERO":
                    token = "num";
                    break;
                case "STRING":
                    token = "cad";
                    break;
                case "VARIABLE":
                case "METODO":
                    token = "id";
                    break;
                case "EOF":
                    token = "$";
                    break;
                default:
                    token = tokenActual.valor;
                    break; // delimitadores, operadores
            }

            System.out.println("Estado: " + estado + " | Token: [" + token + "] | Resultado: " + tablaTransiciones.getTransition(estado, token));
            System.out.println("************************************");
            String resultado = tablaTransiciones.getTransition(estado, token);
            //System.out.println("Resultado: " + resultado);
            if (resultado == null || resultado.isEmpty()) {
                error = true;
                break;
            }

            resultado = resultado.toLowerCase();

            if (resultado.matches("^d\\d+$")) {
                String nuevoEstado = "q" + resultado.substring(1);
                pila.push(token);
                pila.push(nuevoEstado);
                pilaSemantica.push(new Atributos(tokenActual));
                estado = nuevoEstado;
                pos++;

            } else if (resultado.matches("^r\\d+$")) { // REDUCCIÓN
                String numeros = resultado.substring(1);

                AnalizadorSemantico.Produccion p = semantica.getProduccion(Integer.valueOf(numeros)); // Ajustar el +1 si tu JSON es base 1 o 0

                /* System.out.println("Reduccion R" + numeros + " | Produccion: " + p.getIzquierda() + " → " + p.getDerecha());
                System.out.println("Elementos derecha: " + p.getDerecha().size() + " | Tamaño pila semantica: " + pilaSemantica.size());
                 */
                int elementosDerecha = p.getDerecha().size();
                Atributos[] atributosHijos = new Atributos[elementosDerecha];

                for (int i = elementosDerecha - 1; i >= 0; i--) {
                    atributosHijos[i] = pilaSemantica.pop();
                }

                // Es reduccion, por lo que se extre el doble
                int elementosAExtraer = elementosDerecha * 2;
                for (int i = 0; i < elementosAExtraer; i++) {
                    pila.pop();
                }

                Atributos atributoPadre = semantica.ejecutarAccion(p.getAccion(), atributosHijos);

                pilaSemantica.push(atributoPadre);

                String estadoAnterior = pila.peek();
                pila.push(p.getIzquierda());

                String gotoResult = tablaTransiciones.getTransition(estadoAnterior, p.getIzquierda());

                if (gotoResult == null) {
                    error = true;
                    // ERRORALBERTO
                    break;
                }
                if (gotoResult.matches("^\\d+$")) {
                    gotoResult = "q" + gotoResult;
                }
                pila.push(gotoResult);
                estado = gotoResult;

            } else if (resultado.equalsIgnoreCase("ok")) {
                break;
            } else {
                error = true;
                // ERRORALBERTO
                break;
            }
        }

        if (!error) {
            // Cuando termina ok, el tope de la pila semántica es el resultado raíz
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
        return semantica.mensajes;
    }
}
