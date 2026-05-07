package codigo;

import java.util.ArrayList;

public class AnalizadorLexico {

    private final ArrayList<Token> tokens = new ArrayList<>();
    private String cadena;
    private int pos;
    private TablaSimbolos tablaSimbolos = new TablaSimbolos();

    public ArrayList<Token> analizar(String entrada) {
        tokens.clear();
        cadena = entrada;
        pos = 0;

        while (pos < cadena.length()) {

            int inicio = pos; 

            char c = cadena.charAt(pos);
            String s = String.valueOf(c);

            if (Defs.ESPACIO.matcher(s).matches()) {
                pos++;
                continue;
            }

            switch (clasificarCaracter(c)) {

                case "L":
                    procesarTextoGeneral(inicio);
                    break;

                case "D":
                    procesarNumero(inicio);
                    break;

                case "DEL":
                    tokens.add(new Token("DELIMITADOR", s, inicio, 1));
                    pos++;
                    break;

                case "DP":
                    tokens.add(new Token("ASIGNACION", ":", inicio, 1));
                    pos++;
                    break;

                case "MENOR":
                    procesarMenor(inicio);
                    break;

                case "MAYOR":
                    procesarMayor(inicio);
                    break;

                case "OP_ARIT":
                    tokens.add(new Token("OPERADOR", s, inicio, 1));
                    pos++;
                    break;

                case "COM":
                    procesarComentario(); // no genera token
                    break;

                case "STR":
                    procesarString(inicio);
                    break;

                default:
                    tokens.add(new Token("ERROR", s, inicio, 1));
                    pos++;
            }
        }

        return tokens;
    }

    private void procesarString(int inicio) {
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
            tokens.add(new Token("STRING", sb.toString(), inicio, pos - inicio));
        } else {
            tokens.add(new Token("ERROR", sb.toString(), inicio, pos - inicio));
        }
    }

    private void procesarTextoGeneral(int inicio) {
        StringBuilder sb = new StringBuilder();

        while (pos < cadena.length()) {
            char c = cadena.charAt(pos);
            String s = String.valueOf(c);

            boolean esLetra = Defs.L.matcher(s).matches();
            boolean esDigito = Defs.D.matcher(s).matches();

            if (!esLetra && !esDigito) break;

            sb.append(c);
            pos++;
        }

        String lexema = sb.toString();

        if (Defs.PALABRAS_RESERVADAS.contains(lexema)) {
            tokens.add(new Token("PALABRA_RESERVADA", lexema, inicio, pos - inicio));
        } else {
            procesarIdentificador(lexema, inicio);
        }
    }

    private void procesarIdentificador(String lexema, int inicio) {
        if (lexema.startsWith("_")) {
            tokens.add(new Token("VARIABLE", lexema, inicio, lexema.length()));
        } else if (lexema.endsWith("_")) {
            tokens.add(new Token("METODO", lexema, inicio, lexema.length()));
        } else {
            tokens.add(new Token("ERROR", lexema, inicio, lexema.length()));
        }
    }

    private void procesarNumero(int inicio) {
        StringBuilder sb = new StringBuilder();

        if (!appendDigitos(sb)) {
            tokens.add(new Token("ERROR", "Número mal formado", inicio, pos - inicio));
            return;
        }

        // Decimal
        if (peek('.')) {
            sb.append('.');
            pos++;
            if (!appendDigitos(sb)) {
                tokens.add(new Token("ERROR", "Decimal inválido", inicio, pos - inicio));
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
                tokens.add(new Token("ERROR", "Exponente inválido", inicio, pos - inicio));
                return;
            }
        }

        tokens.add(new Token("NUMERO", sb.toString(), inicio, pos - inicio));
    }

    private boolean appendDigitos(StringBuilder sb) {
        boolean encontrado = false;

        while (pos < cadena.length()) {
            char c = cadena.charAt(pos);

            if (Character.isDigit(c)) {
                sb.append(c);
                pos++;
                encontrado = true;
            } else break;
        }

        return encontrado;
    }

    private void procesarComentario() {
        if (peek('#') && peekNext('-')) {
            pos += 2;

            while (pos < cadena.length()) {
                if (peek('-') && peekNext('#')) {
                    pos += 2;
                    return;
                }
                pos++;
            }
        }
    }

    private void procesarMenor(int inicio) {
        if (peekNext('=')) {
            tokens.add(new Token("OPERADOR", "<=", inicio, 2));
            pos += 2;
        } else {
            tokens.add(new Token("OPERADOR", "<", inicio, 1));
            pos++;
        }
    }

    private void procesarMayor(int inicio) {
        if (peekNext('=')) {
            tokens.add(new Token("OPERADOR", ">=", inicio, 2));
            pos += 2;
        } else {
            tokens.add(new Token("OPERADOR", ">", inicio, 1));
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

        if (Defs.L.matcher(s).matches()) return "L";
        if (Defs.D.matcher(s).matches()) return "D";
        if (Defs.DELIMITADOR.matcher(s).matches()) return "DEL";
        if (Defs.OPER_ARIT.matcher(s).matches()) return "OP_ARIT";
        if (Defs.DOBLEPUNTO.matcher(s).matches()) return "DP";
        if (Defs.MENORQUE.matcher(s).matches()) return "MENOR";
        if (Defs.MAYORQUE.matcher(s).matches()) return "MAYOR";
        if (Defs.GATO.matcher(s).matches()) return "COM";
        if (Defs.COMILLA_SIMPLE.matcher(s).matches()) return "STR";

        return "";
    }

    public String formatearTokens() {
        StringBuilder salida = new StringBuilder();
        for (Token token : tokens) {
            salida.append("<")
                  .append(token.tipo)
                  .append(", ")
                  .append(token.valor)
                  .append("> ");
        }
        return salida.toString();
    }

    public static class Token {
        public String tipo;
        public String valor;
        public int inicio;
        public int longitud;

        public Token(String tipo, String valor, int inicio, int longitud) {
            this.tipo = tipo;
            this.valor = valor;
            this.inicio = inicio;
            this.longitud = longitud;
        }
    }
}