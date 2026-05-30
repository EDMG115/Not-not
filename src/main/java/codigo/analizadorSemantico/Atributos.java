package codigo.analizadorSemantico;

import java.util.ArrayList;
import java.util.List;

import codigo.TablaSimbolos;
import codigo.analizadorLexico.AnalizadorLexico.Token;

public class Atributos {
    public String tipo; // "num", "cad", "bool", "null", "ok", "error"
    public String valor; // El valor, por ejemplo: "5", "hola", "miVariable_"
    public Object valorEvaluado; //
    public TablaSimbolos TS;
    public List<String> lista;
    public List<Object> listaValores;
    public List<String> listaNombres; // nombres de los parámetros formales del método

    public String tipo_izq;
    public Object valorIzq;
    public Object valorDer;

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

        switch (t.tipo) {

            case "NUMERO":

                this.tipo = "num";
                this.valorEvaluado = Integer.parseInt(t.valor);
                break;
            case "STRING":
                this.tipo = "cad";
                this.valorEvaluado = t.valor;
                break;
            case "BOOLEANO":
                this.tipo = "bool";
                this.valorEvaluado = Boolean.parseBoolean(t.valor);
                break;
            case "null":
                this.tipo = "null";
                this.valorEvaluado = null;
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
        String aux = "----Atributos--- \n" +
                "Tipo: " + this.tipo + "\n" +
                "Valor: " + this.valor + "\n" +
                "Valor Evaluado: " + this.valorEvaluado + "\n" +
                "Columna: " + this.columna + "\n" +
                "-----------------------";
        return aux;
    }
}
