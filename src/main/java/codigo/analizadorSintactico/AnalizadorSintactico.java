package codigo.analizadorSintactico;

import java.util.ArrayList;
import java.util.Stack;

import codigo.analizadorLexico.AnalizadorLexico.Token;
import codigo.analizadorSemantico.AnalizadorSemantico;
import codigo.analizadorSemantico.AnalizadorSemantico.Produccion;

public class AnalizadorSintactico {

    private final ArrayList<Token> tokens;
    private int pos;
    private AnalizadorSemantico semantica;
    TablaTransiciones tablaTransiciones = new TablaTransiciones();
    private String estado;
    private Stack<String> pila = new Stack<>();

    public AnalizadorSintactico(ArrayList<Token> tokens, AnalizadorSemantico semantica) {
        this.tokens = tokens;
        this.semantica = semantica;
    }

    public boolean analizar(String entrada) {
        boolean error = false;

        pos = 0;
        pila.clear();
        pila.push("$");
        pila.push("0");
        estado = "0";

        while (pos < tokens.size()) {
            String token = tokens.get(pos).valor;

            String resultado = tablaTransiciones.getTransition(estado, token);

            if (resultado == null || resultado.isEmpty()) {
                error = true;
                // ERRORALBERTO
                break; 
            }

            resultado = resultado.toLowerCase(); // Siembre va a ser d, r o numero

            if (resultado.matches("^d\\d+$")) { // Desplazamiento
                String numeros = resultado.substring(1);
                
                pila.push(token);
                pila.push(numeros);
                
                estado = numeros;
                pos++; 

            } else if (resultado.matches("^r\\d+$")) { // Reduccion
                String numeros = resultado.substring(1);
                
                AnalizadorSemantico.Produccion p = semantica.getProduccion(Integer.valueOf(numeros) + 1);

                int elementosAExtraer = p.getDerecha().size() * 2;
                for (int i = 0; i < elementosAExtraer; i++) {
                    pila.pop();
                }

                // Aqui va a ir las reglas gramaticales.
                // AnalizadorSemantico.callAccion(p.getAccion()); 
            
                String estadoAnterior = pila.peek();
                pila.push(p.getIzquierda());

                String gotoResult = tablaTransiciones.getTransition(estadoAnterior, p.getIzquierda());

                if (gotoResult == null) {
                    error = true;
                    // ERRORALBERTO
                    break;
                }

                pila.push(gotoResult);
                estado = gotoResult;
                

            } else if (resultado.equals("ok")) { 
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