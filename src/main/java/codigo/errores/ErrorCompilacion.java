package codigo.errores;

public class ErrorCompilacion {

    public final Fase fase;
    public final String codigo;
    public final String mensaje;
    public final int linea;
    public final int columna;
    public final String lexema;
    public final String sugerencia;

    public ErrorCompilacion(Fase fase, String codigo, String mensaje,
                            int linea, int columna, String lexema, String sugerencia) {
        this.fase = fase;
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.linea = linea;
        this.columna = columna;
        this.lexema = lexema;
        this.sugerencia = sugerencia;
    }

    public String formatear() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(fase.getEtiqueta()).append(" ").append(codigo).append("] ");
        sb.append("línea ").append(linea).append(", columna ").append(columna);
        if (lexema != null && !lexema.isEmpty()) {
            sb.append(" — cerca de '").append(lexema).append("'");
        }
        sb.append("\n  ").append(mensaje);
        if (sugerencia != null && !sugerencia.isEmpty()) {
            sb.append("\n  → Sugerencia: ").append(sugerencia);
        }
        return sb.toString();
    }
}
