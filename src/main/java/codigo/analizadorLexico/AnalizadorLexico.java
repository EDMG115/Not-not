package codigo.analizadorLexico;

import java.util.ArrayList;

import codigo.errores.CatalogoErrores;
import codigo.errores.ErrorCompilacion;
import codigo.errores.GestorErrores;

public class AnalizadorLexico {

    private final ArrayList<Token> tokens = new ArrayList<>();
    private String cadena;
    private int pos;
    private GestorErrores gestor;

    public void setGestor(GestorErrores gestor) {
        this.gestor = gestor;
    }

    private void reportar(ErrorCompilacion err) {
        if (gestor != null) {
            gestor.reportar(err);
        }
    }

    public ArrayList<Token> analizar(String entrada) {
        tokens.clear();
        cadena = entrada;
        pos = 0;

        while (pos < cadena.length()) {

            int inicio = pos;
            int[] posInicial = obtenerPosicion(inicio);
            int lineaInicio = posInicial[0];
            int columnaInicio = posInicial[1];

            char c = cadena.charAt(pos);
            String s = String.valueOf(c);

            if (Defs.ESPACIO.matcher(s).matches()) {
                pos++;
                continue;
            }

            switch (clasificarCaracter(c)) {

                case "L":
                    procesarTextoGeneral(inicio, lineaInicio, columnaInicio);
                    break;

                case "D":
                    procesarNumero(inicio, lineaInicio, columnaInicio);
                    break;

                case "DEL":
                    tokens.add(new Token("DELIMITADOR", s, inicio, 1, lineaInicio, columnaInicio));
                    pos++;
                    break;

                case "DP":
                    tokens.add(new Token("ASIGNACION", ":", inicio, 1, lineaInicio, columnaInicio));
                    pos++;
                    break;

                case "MENOR":
                    procesarMenor(inicio, lineaInicio, columnaInicio);
                    break;

                case "MAYOR":
                    procesarMayor(inicio, lineaInicio, columnaInicio);
                    break;

                case "OP_ARIT":
                    tokens.add(new Token("OPERADOR", s, inicio, 1, lineaInicio, columnaInicio));
                    pos++;
                    break;

                case "COM":
                    procesarComentario(inicio, lineaInicio, columnaInicio);
                    break;

                case "STR":
                    procesarString(inicio, lineaInicio, columnaInicio);
                    break;

                case "IGUAL":
                    tokens.add(new Token("OPERADOR", "=", inicio, 1, lineaInicio, columnaInicio));
                    pos++;
                break;

                default:
                    tokens.add(new Token("ERROR", s, inicio, 1, lineaInicio, columnaInicio));
                    reportar(CatalogoErrores.caracterDesconocido(c, lineaInicio, columnaInicio));
                    pos++;
            }
        }

        return tokens;
    }

    private void procesarString(int inicio, int lineaInicio, int columnaInicio) {
        pos++; // saltar '

        StringBuilder sb = new StringBuilder();
        boolean cerrada = false;

        while (pos < cadena.length()) {
            char c = cadena.charAt(pos);

            if (c == '\'') {
                pos++;
                cerrada = true;
                break;
            }

            sb.append(c);
            pos++;
        }

        if (cerrada) {
            tokens.add(new Token("STRING", sb.toString(), inicio, pos - inicio, lineaInicio, columnaInicio));
        } else {
            tokens.add(new Token("ERROR", sb.toString(), inicio, pos - inicio, lineaInicio, columnaInicio));
            reportar(CatalogoErrores.stringSinCerrar(sb.toString(), lineaInicio, columnaInicio));
        }
    }

    private void procesarTextoGeneral(int inicio, int lineaInicio, int columnaInicio) {
        StringBuilder sb = new StringBuilder();

        while (pos < cadena.length()) {
            char c = cadena.charAt(pos);
            String s = String.valueOf(c);

            boolean esLetra = Defs.L.matcher(s).matches();
            boolean esDigito = Defs.D.matcher(s).matches();

            if (!esLetra && !esDigito)
                break;

            sb.append(c);
            pos++;
        }

        String lexema = sb.toString();

        if (lexema.equals("true") || lexema.equals("false")) {
            tokens.add(new Token("BOOLEANO", lexema, inicio, pos - inicio, lineaInicio, columnaInicio));
        }

        else if (lexema.equals("null")) {
            tokens.add(new Token("null", lexema, inicio, pos - inicio, lineaInicio, columnaInicio));
        }

        else if (Defs.PALABRAS_RESERVADAS.contains(lexema)) {
            tokens.add(new Token("PALABRA_RESERVADA", lexema, inicio, pos - inicio, lineaInicio, columnaInicio));
        }

        else {
            procesarIdentificador(lexema, inicio, lineaInicio, columnaInicio);
        }
    }

    private void procesarIdentificador(String lexema, int inicio, int lineaInicio, int columnaInicio) {
        if (lexema.equals("SPIFF")) {
            tokens.add(new Token("METODO", lexema, inicio, lexema.length(), lineaInicio, columnaInicio));
            return;
        }

        if (lexema.startsWith("_")) {
            tokens.add(new Token("VARIABLE", lexema, inicio, lexema.length(), lineaInicio, columnaInicio));
        } else if (lexema.endsWith("_")) {
            tokens.add(new Token("METODO", lexema, inicio, lexema.length(), lineaInicio, columnaInicio));
        } else {
            tokens.add(new Token("ERROR", lexema, inicio, lexema.length(), lineaInicio, columnaInicio));
            reportar(CatalogoErrores.identificadorInvalido(lexema, lineaInicio, columnaInicio));
        }
    }

    private void procesarNumero(int inicio, int lineaInicio, int columnaInicio) {
        StringBuilder sb = new StringBuilder();

        if (!appendDigitos(sb)) {
            tokens.add(new Token("ERROR", "Numero mal formado", inicio, pos - inicio, lineaInicio, columnaInicio));
            reportar(CatalogoErrores.numeroMalFormado(sb.toString(), lineaInicio, columnaInicio));
            return;
        }

        // Decimal
        if (peek('.')) {
            sb.append('.');
            pos++;
            if (!appendDigitos(sb)) {
                tokens.add(new Token("ERROR", "Decimal invalido", inicio, pos - inicio, lineaInicio, columnaInicio));
                reportar(CatalogoErrores.decimalInvalido(sb.toString(), lineaInicio, columnaInicio));
                return;
            }
        }

        // Exponencial ^^
        if (peek('^') && peekNext('^')) {
            sb.append("^^");
            pos += 2;

            if (peek('+') || peek('-')) {
                sb.append(cadena.charAt(pos));
                pos++;
            }

            if (!appendDigitos(sb)) {
                tokens.add(new Token("ERROR", "Exponente inválido", inicio, pos - inicio, lineaInicio, columnaInicio));
                reportar(CatalogoErrores.exponenteInvalido(sb.toString(), lineaInicio, columnaInicio));
                return;
            }
        }

        tokens.add(new Token("NUMERO", sb.toString(), inicio, pos - inicio, lineaInicio, columnaInicio));
    }

    private boolean appendDigitos(StringBuilder sb) {
        boolean encontrado = false;

        while (pos < cadena.length()) {
            char c = cadena.charAt(pos);

            if (Character.isDigit(c)) {
                sb.append(c);
                pos++;
                encontrado = true;
            } else
                break;
        }

        return encontrado;
    }

    private void procesarComentario(int inicio, int lineaInicio, int columnaInicio) {
        if (peek('#') && peekNext('-')) {

            pos += 2;
            while (pos < cadena.length()) {
                if (peek('-') && peekNext('#')) {
                    pos += 2;
                    return;
                }
                pos++;
            }
            tokens.add(new Token("ERROR", "Comentario no cerrado", inicio, pos - inicio, lineaInicio, columnaInicio));
            reportar(CatalogoErrores.comentarioSinCerrar(lineaInicio, columnaInicio));

        } else {
            tokens.add(new Token("ERROR", "Error de formato", inicio, 1, lineaInicio, columnaInicio));
            reportar(CatalogoErrores.comentarioMalFormado(lineaInicio, columnaInicio));
            pos++;
        }
    }

    private void procesarMenor(int inicio, int lineaInicio, int columnaInicio) {
        if (peekNext('=')) {
            tokens.add(new Token("OPERADOR", "<=", inicio, 2, lineaInicio, columnaInicio));
            pos += 2;
        } else {
            tokens.add(new Token("OPERADOR", "<", inicio, 1, lineaInicio, columnaInicio));
            pos++;
        }
    }

    private void procesarMayor(int inicio, int lineaInicio, int columnaInicio) {
        if (peekNext('=')) {
            tokens.add(new Token("OPERADOR", ">=", inicio, 2, lineaInicio, columnaInicio));
            pos += 2;
        } else {
            tokens.add(new Token("OPERADOR", ">", inicio, 1, lineaInicio, columnaInicio));
            pos++;
        }
    }

    private boolean peek(char expected) {
        return pos < cadena.length() && cadena.charAt(pos) == expected;
    }

    private boolean peekNext(char expected) {
        return pos + 1 < cadena.length() && cadena.charAt(pos + 1) == expected;
    }

    private String clasificarCaracter(char c) {
        String s = String.valueOf(c);

        if (Defs.L.matcher(s).matches())
            return "L";
        if (Defs.D.matcher(s).matches())
            return "D";
        if (Defs.DELIMITADOR.matcher(s).matches())
            return "DEL";
        if (Defs.IGUAL.matcher(s).matches())
            return "IGUAL";
        if (Defs.OPER_ARIT.matcher(s).matches())
            return "OP_ARIT";
        if (Defs.DOBLEPUNTO.matcher(s).matches())
            return "DP";
        if (Defs.MENORQUE.matcher(s).matches())
            return "MENOR";
        if (Defs.MAYORQUE.matcher(s).matches())
            return "MAYOR";
        if (Defs.GATO.matcher(s).matches())
            return "COM";
        if (Defs.COMILLA_SIMPLE.matcher(s).matches())
            return "STR";

        return "";
    }

    public String formatearTokens() {
        StringBuilder salida = new StringBuilder();
        for (Token token : tokens) {
            salida.append("<")
                    .append(token.tipo)
                    .append(", ")
                    .append(token.valor)
                    .append(", L:")
                    .append(token.linea)
                    .append(", C:")
                    .append(token.columna)
                    .append("> ");
        }
        return salida.toString();
    }

    public static class Token {
        public String tipo;
        public String valor;
        public int inicio;
        public int longitud;
        public int linea;
        public int columna;

        public Token(String tipo, String valor, int inicio, int longitud, int linea, int columna) {
            this.tipo = tipo;
            this.valor = valor;
            this.inicio = inicio;
            this.longitud = longitud;
            this.linea = linea;
            this.columna = columna;
        }
    }

    private int[] obtenerPosicion(int indice) {
        int[] posicion = new int[2];
        posicion[0] = 1;
        posicion[1] = 1;

        for (int i = 0; i < indice && i < cadena.length(); i++) {
            if (cadena.charAt(i) == '\n') {
                posicion[0]++;
                posicion[1] = 1;
            } else {
                posicion[1]++;
            }
        }

        return posicion;
    }
}