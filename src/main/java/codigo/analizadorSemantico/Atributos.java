package codigo.analizadorSemantico;

import java.util.ArrayList;
import java.util.List;

import codigo.TablaSimbolos;
import codigo.analizadorLexico.AnalizadorLexico.Token;

public class Atributos {
    public String tipo;  
    public String valor;
    public TablaSimbolos TS;
    public List<String> lista;

    public String tipo_izq;

    public int linea;
    public int columna;

    public String op;
    public String tipoDer;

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
                this.tipo = t.valor.contains(".") ? "real" : "int";
                break;
            case "STRING":
                this.tipo = "cad";
                break;
            case "BOOLEANO":
                this.tipo = "bool";
                break;
            case "null":
                this.tipo = "null";
                break;
            case "VARIABLE":
            case "METODO":
                this.tipo = "id";
                break;
            default:
                this.tipo = "";
                break;
        }
    }

    @Override
    public String toString() {
        return "----Atributos---\n"
                + "Tipo: "    + this.tipo   + "\n"
                + "Valor: "   + this.valor  + "\n"
                + "Columna: " + this.columna + "\n"
                + "-----------------------";
    }
}