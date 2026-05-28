package codigo.errores;

public enum Fase {
    LEXICO("LÉXICO"),
    SINTACTICO("SINTÁCTICO"),
    SEMANTICO("SEMÁNTICO");

    private final String etiqueta;

    Fase(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
