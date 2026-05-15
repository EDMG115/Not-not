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

    public boolean analizar(String entrada) {
        boolean error = false;

        pos = 0;
        pila.clear();
        pilaSemantica.clear(); 
        pila.push("$");
        pila.push("0");
        estado = "0";

        while (pos < tokens.size()) {

            Token tokenActual = tokens.get(pos);
            String token = tokenActual.tipo; 

            String resultado = tablaTransiciones.getTransition(estado, token);

            if (resultado == null || resultado.isEmpty()) {
                error = true;
                // ERRORALBERTO
                break; 
            }

            resultado = resultado.toLowerCase(); // Siempre va a ser d, r o numero

            if (resultado.matches("^d\\d+$")) { // DESPLAZAMIENTO
                String numeros = resultado.substring(1);
                
                // Pila sintactica
                pila.push(token); 
                pila.push(numeros);
                                
                pilaSemantica.push(new Atributos(tokenActual)); 
                
                estado = numeros;
                pos++; 

            } else if (resultado.matches("^r\\d+$")) { // REDUCCIÓN
                String numeros = resultado.substring(1);
                
                AnalizadorSemantico.Produccion p = semantica.getProduccion(Integer.valueOf(numeros)); // Ajustar el +1 si tu JSON es base 1 o 0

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