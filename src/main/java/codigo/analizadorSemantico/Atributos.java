package codigo.analizadorSemantico;

import java.util.ArrayList;
import java.util.List;

import codigo.TablaSimbolos;
import codigo.analizadorLexico.AnalizadorLexico.Token;

public class Atributos {
    public String tipo; // "num", "cad", "bool", "null", "ok", "error"
    public String valor; // El valor, por ejemplo: "5", "hola", "miVariable_"
    public TablaSimbolos TS;
    public List<String> lista;
 
    public String tipo_izq;
 
    public int linea;
    public int columna;
 
    public String op;      // operador relacional
    public String tipoDer; // tipo del lado derecho
 
    public Atributos() {
        this.lista = new ArrayList<>();
    }
 
    public Atributos(Token t) {
        this();
        this.valor   = t.valor;
        this.linea   = t.linea;
        this.columna = t.columna;
 
        switch (t.tipo) {
            case "NUMERO":
                this.tipo = "num";
                break;
            case "STRING":
                this.tipo = "cad";
                break;
            case "BOOLEANO":    // true / false
                this.tipo = "bool";
                break;
            case "NULO":        // null        
                this.tipo = "null";
                break;
            case "VARIABLE":
            case "METODO":
                this.tipo = "id";
                break;
            default:
                // Palabras reservadas, operadores, delimitadores
                this.tipo = "";
                break;
        }
    }
    
    @Override
    public String toString(){
        String aux= "----Atributos--- \n"+
                "Tipo: "+this.tipo+"\n"+
                "Valor: "+this.valor+"\n"+
                "Columna: "+this.columna+"\n"+
                "-----------------------";
        return aux;
    }
}
