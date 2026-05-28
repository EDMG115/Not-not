package codigo.errores;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GestorErrores {

    private final List<ErrorCompilacion> errores = new ArrayList<>();

    public void reportar(ErrorCompilacion e) {
        errores.add(e);
    }

    public void reportar(Fase fase, String codigo, String mensaje,
                         int linea, int columna, String lexema, String sugerencia) {
        errores.add(new ErrorCompilacion(fase, codigo, mensaje, linea, columna, lexema, sugerencia));
    }

    public boolean hayErrores() {
        return !errores.isEmpty();
    }

    public boolean hayErroresDe(Fase fase) {
        return errores.stream().anyMatch(e -> e.fase == fase);
    }

    public int cantidad() {
        return errores.size();
    }

    public List<ErrorCompilacion> getErrores() {
        return errores;
    }

    public void limpiar() {
        errores.clear();
    }

    public List<String> formatear() {
        List<ErrorCompilacion> ordenados = new ArrayList<>(errores);
        ordenados.sort(Comparator.comparingInt((ErrorCompilacion e) -> e.linea)
                .thenComparingInt(e -> e.columna));

        List<String> salida = new ArrayList<>();
        for (ErrorCompilacion e : ordenados) {
            salida.add(e.formatear());
        }
        return salida;
    }

    public String resumen() {
        if (errores.isEmpty()) {
            return "Compilación exitosa.";
        }
        long lex = errores.stream().filter(e -> e.fase == Fase.LEXICO).count();
        long sin = errores.stream().filter(e -> e.fase == Fase.SINTACTICO).count();
        long sem = errores.stream().filter(e -> e.fase == Fase.SEMANTICO).count();
        return "Compilación finalizada con " + errores.size() + " error(es): "
                + lex + " léxico(s), " + sin + " sintáctico(s), " + sem + " semántico(s).";
    }
}
