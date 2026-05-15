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

        while (pos < tokens.size()) {

            Token tokenActual = tokens.get(pos);
            String token;
            switch (tokenActual.tipo) {
                case "PALABRA_RESERVADA":
                    token = tokenActual.valor; // "INICIO", "FIN", "DONDE", etc.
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
                default:
                    token = tokenActual.valor; // operadores, delimitadores: usar el valor directo
                    break;
            }

            String resultado = tablaTransiciones.getTransition(estado, token);

            if (resultado == null || resultado.isEmpty()) {
                error = true;
                // ERRORALBERTO
                break; 
            }

            resultado = resultado.toLowerCase(); // Siempre va a ser d, r o numero

            if (resultado.matches("^d\\d+$")) { // DESPLAZAMIENTO
                String numeros ="q"+ resultado.substring(1);
                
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
        resultadoFinal = "Error sintáctico en token: " + 
            (pos < tokens.size() ? tokens.get(pos).valor + " (línea " + tokens.get(pos).linea + ")" : "fin de entrada");
    }
    
    return error;
}
     public String getpila(){
        String aux=" ";
        for (int i = 0; i < pila.size(); i++) {
           aux=aux+pila.get(i);
        }
        return aux;
    }
    public String getpilaSemantica(){
        return resultadoFinal;
    }
}