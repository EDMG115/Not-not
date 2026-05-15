package codigo.analizadorSemantico;

import java.util.ArrayList;
import java.util.List;

import codigo.TablaSimbolos;
import codigo.analizadorLexico.AnalizadorLexico.Token;

public class Atributos {
    public String tipo; // "num", "cad", "bool", "ok", "error"
    public String valor; // El texto real (ej. "5", "hola", "miVariable_")
    public TablaSimbolos TS;
    public List<String> lista;

    public String tipo_izq;

    public int linea;
    public int columna;

    public String op; // operador relacional
    public String tipoDer; // tipo del lado derecho

    public Atributos() {
        this.lista = new ArrayList<>();
    }

    public Atributos(Token t) {
        this();
        this.valor = t.valor;
        this.linea = t.linea;
        this.columna = t.columna;

        // Se traduce de lexico a semantico
        if (t.tipo.equals("NUMERO")) {
            this.tipo = "num";
        } else if (t.tipo.equals("STRING")) {
            this.tipo = "cad";
        } else if (t.tipo.equals("VARIABLE") || t.tipo.equals("METODO")) {
            this.tipo = "id";
        } else {
            this.tipo = ""; // Palabras reservadas, operadores, delimitadores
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