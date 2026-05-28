package codigo.errores;

public class CatalogoErrores {

    // ============================================================
    //                     ERRORES LÉXICOS
    // ============================================================

    public static ErrorCompilacion caracterDesconocido(char c, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.LEXICO, "L001",
                "Carácter '" + c + "' no reconocido por el lenguaje.",
                linea, columna, String.valueOf(c),
                "Elimina el carácter o reemplázalo por uno válido. Recuerda que los identificadores usan letras, dígitos y '_'."
        );
    }

    public static ErrorCompilacion stringSinCerrar(String lexema, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.LEXICO, "L002",
                "Cadena de texto sin cerrar.",
                linea, columna, lexema,
                "Agrega una comilla simple ' al final de la cadena. Ejemplo: 'hola'"
        );
    }

    public static ErrorCompilacion comentarioSinCerrar(int linea, int columna) {
        return new ErrorCompilacion(
                Fase.LEXICO, "L003",
                "Comentario multilínea sin cerrar.",
                linea, columna, "#-",
                "Cierra el comentario con -# antes del final del archivo."
        );
    }

    public static ErrorCompilacion comentarioMalFormado(int linea, int columna) {
        return new ErrorCompilacion(
                Fase.LEXICO, "L004",
                "Símbolo '#' suelto. Los comentarios deben abrir con '#-'.",
                linea, columna, "#",
                "Usa #- para iniciar un comentario y -# para cerrarlo."
        );
    }

    public static ErrorCompilacion numeroMalFormado(String lexema, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.LEXICO, "L005",
                "Número mal formado: '" + lexema + "'.",
                linea, columna, lexema,
                "Un número válido tiene la forma: 123, 12.5 o 1.5^^+3."
        );
    }

    public static ErrorCompilacion decimalInvalido(String lexema, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.LEXICO, "L006",
                "Parte decimal incompleta en '" + lexema + "'.",
                linea, columna, lexema,
                "Después del '.' debe haber al menos un dígito. Ejemplo: 3.14"
        );
    }

    public static ErrorCompilacion exponenteInvalido(String lexema, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.LEXICO, "L007",
                "Exponente mal formado en '" + lexema + "'.",
                linea, columna, lexema,
                "Después de ^^ debe haber un signo opcional (+/-) seguido de dígitos. Ejemplo: 2.5^^+3"
        );
    }

    public static ErrorCompilacion identificadorInvalido(String lexema, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.LEXICO, "L008",
                "Identificador inválido: '" + lexema + "'.",
                linea, columna, lexema,
                "Las variables deben empezar con '_' (ej. _VAR) y los métodos terminar con '_' (ej. CALC_)."
        );
    }

    // ============================================================
    //                   ERRORES SINTÁCTICOS
    // ============================================================

    public static ErrorCompilacion tokenInesperado(String lexema, String esperados,
                                                    int linea, int columna) {
        String sugerencia;
        if (esperados == null || esperados.isEmpty()) {
            sugerencia = "Revisa la estructura del programa. Recuerda que todo debe ir entre INICIO { ... } FIN.";
        } else {
            sugerencia = "Se esperaba uno de: " + esperados + ".";
        }
        return new ErrorCompilacion(
                Fase.SINTACTICO, "S001",
                "Token inesperado: '" + lexema + "'.",
                linea, columna, lexema,
                sugerencia
        );
    }

    public static ErrorCompilacion finInesperado(int linea, int columna) {
        return new ErrorCompilacion(
                Fase.SINTACTICO, "S002",
                "Fin de archivo inesperado.",
                linea, columna, "<EOF>",
                "Probablemente falta cerrar un bloque con '}' o terminar el programa con FIN."
        );
    }

    // ============================================================
    //                    ERRORES SEMÁNTICOS
    // ============================================================

    public static ErrorCompilacion variableRedeclarada(String id, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.SEMANTICO, "E001",
                "La variable '" + id + "' ya fue declarada en este ámbito.",
                linea, columna, id,
                "Usa otro nombre o asigna sin volver a declarar: " + id + ": <nuevoValor>;"
        );
    }

    public static ErrorCompilacion identificadorNoDeclarado(String id, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.SEMANTICO, "E002",
                "El identificador '" + id + "' no ha sido declarado.",
                linea, columna, id,
                "Declara la variable antes de usarla: " + id + ": <valor>; o verifica que el método exista."
        );
    }

    public static ErrorCompilacion tiposIncompatibles(String operador, String tipoIzq, String tipoDer, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.SEMANTICO, "E003",
                "No se puede aplicar el operador '" + operador + "' entre " + tipoIzq + " y " + tipoDer + ".",
                linea, columna, operador,
                "Verifica que ambos operandos sean del mismo tipo compatible con '" + operador + "'."
        );
    }

    public static ErrorCompilacion operandoNoBooleano(String operador, String tipoEncontrado, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.SEMANTICO, "E004",
                "El operador '" + operador + "' requiere operandos booleanos pero recibió " + tipoEncontrado + ".",
                linea, columna, operador,
                "Usa expresiones que devuelvan true/false. Ejemplo: _A < _B AND _C > 0."
        );
    }

    public static ErrorCompilacion condicionNoBooleana(String contexto, String tipoEncontrado, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.SEMANTICO, "E005",
                "La condición de '" + contexto + "' debe ser booleana, no " + tipoEncontrado + ".",
                linea, columna, contexto,
                "Usa una expresión que produzca true/false dentro de [ ]. Ejemplo: " + contexto + "[_X > 0] { ... }"
        );
    }

    public static ErrorCompilacion metodoRedefinido(String id, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.SEMANTICO, "E006",
                "El método '" + id + "' ya fue definido.",
                linea, columna, id,
                "Cambia el nombre del método o elimina la definición duplicada."
        );
    }

    public static ErrorCompilacion parametrosIncompatibles(String id, String esperados, String recibidos, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.SEMANTICO, "E007",
                "La llamada a '" + id + "' no coincide con los parámetros esperados.",
                linea, columna, id,
                "Se esperaba (" + esperados + ") y se recibió (" + recibidos + ")."
        );
    }

    public static ErrorCompilacion comparacionInvalida(String op, String tipoIzq, String tipoDer, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.SEMANTICO, "E008",
                "Comparación inválida: '" + tipoIzq + " " + op + " " + tipoDer + "'.",
                linea, columna, op,
                "Solo puedes comparar números entre sí. Cadenas solo soportan '='."
        );
    }

    public static ErrorCompilacion tipoIncompatibleReasignacion(String id, String tipoVar,
                                                                 String tipoNuevo, int linea, int columna) {
        return new ErrorCompilacion(
                Fase.SEMANTICO, "E009",
                "No se puede asignar un valor de tipo " + tipoNuevo + " a '" + id
                        + "', que es de tipo " + tipoVar + ".",
                linea, columna, id,
                "Asigna un valor del mismo tipo (" + tipoVar + ") o revisa la declaración original de '" + id + "'."
        );
    }
    public static ErrorCompilacion divisionEntreCero(
        int linea, int columna) {

    return new ErrorCompilacion(
            Fase.SEMANTICO,
            "E010",
            "División entre cero.",
            linea,
            columna,
            "/",
            "El denominador de una división no puede ser 0."
    );
}
}
