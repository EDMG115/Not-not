package codigo.analizadorLexico;

import java.util.Set;
import java.util.regex.Pattern;

public class Defs {

    // Palabras reservadas
    public static final Set<String> PALABRAS_RESERVADAS = Set.of(
        "INICIO", "FIN", "INCLUYE", "SEND", "DONDE",
        "ENCASO", "SINO", "SPIFF", "AND", "OR", "NOT"
    );

    // Patrones
    public static final Pattern L = Pattern.compile("[A-Z_]", Pattern.CASE_INSENSITIVE);
    public static final Pattern D = Pattern.compile("[0-9]");
    public static final Pattern ESPACIO = Pattern.compile("\\s");

    public static final Pattern OPER_ARIT = Pattern.compile("[|+\\-*/]");
    public static final Pattern MENORQUE = Pattern.compile("<");
    public static final Pattern MAYORQUE = Pattern.compile(">");
    public static final Pattern DOBLEPUNTO = Pattern.compile(":");
    public static final Pattern PUNTO = Pattern.compile("\\.");
    public static final Pattern MASMENOS = Pattern.compile("[+\\-]");
    public static final Pattern DELIMITADOR = Pattern.compile("[.,(){}\\[\\]=;]");
    public static final Pattern GIONBAJO = Pattern.compile("_");
    public static final Pattern GATO = Pattern.compile("#");
    public static final Pattern COMILLA_SIMPLE = Pattern.compile("'");

    public static final Pattern ELEVADO = Pattern.compile("\\^");
    public static final Pattern GUION = Pattern.compile("-");
    public static final Pattern IGUAL = Pattern.compile("=");
}