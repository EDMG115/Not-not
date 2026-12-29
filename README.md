# Not-not

An educational programming language with a built-in editor, written in **Java** with **Swing** as a project for the course *Lenguajes y Autómatas II* (Languages and Automata II).

## Features

- Editor with line numbers, syntax highlighting and adjustable font size.
- Live lexical analysis as you type.
- Syntax and semantic analysis when you run the code.
- Errors are marked in the code, with an explanation when you hover over them.
- Symbol table (tokens) and syntax-check table.
- Output console and a built-in example program.

## Requirements

- [JDK](https://adoptium.net/) 20 or later
- [Apache Maven](https://maven.apache.org/download.cgi) 3.8 or later
- Git

## Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/EDMG115/LyAII-Proyecto.git
   cd LyAII-Proyecto
   ```

2. Check your versions:

   ```bash
   java -version
   mvn -version
   ```

3. Build and run:

   ```bash
   mvn compile exec:java "-Dexec.mainClass=Principal"
   ```

You can also open the folder as a Maven project in **NetBeans** and run `Principal.java`.

## The language

Every program goes between `INICIO {` and `} FIN`.

```text
INICIO {
    #- Variables -#
    _A: 10;
    _B: 20;

    #- Method with a conditional -#
    MAYOR_() {
        DONDE[_A > _B]{
            _RES: _A;
        } SINO {
            _RES: _B;
        }
        SEND _RES;
    }

    SPIFF('The larger one is:');
    SPIFF(MAYOR_());
} FIN
```

| Element | Syntax |
|---|---|
| Variable | Starts with `_`: `_TOTAL: 5;` |
| Method | Ends with `_`: `SALUDO_(){ ... SEND value; }` |
| Print | `SPIFF(value);` |
| Conditional | `DONDE[...]{ } ENCASO[...]{ } SINO { }` (`SINO` is required) |
| Return | `SEND value;` |
| Includes | `INCLUYE {'file', 'library'}` |
| Comment | `#- text -#` |
| Value types | Numbers, strings (`'text'`), `true`, `false`, `null` |
| Arithmetic | `+` `-` `*` `/` |
| Relational | `<` `>` `<=` `>=` `=` |
| Logical | `AND` `OR` `NOT` |

The keywords are Spanish: `INICIO` (start), `FIN` (end), `INCLUYE` (include), `SEND` (return), `DONDE` (if), `ENCASO` (else if), `SINO` (else) and `SPIFF` (print).

## Documentation

The [`src/docs`](src/docs/README.md) folder contains the user manual, the grammar, the SLR analysis (FIRST and FOLLOW sets, transition table) and an annotated example program. The PDFs in that folder are in Spanish.

## Structure

```text
src/main/java/
├── Principal.java              # Entry point
├── vista/Ventana.java          # Graphical interface
└── codigo/
    ├── Controlador.java        # Connects the interface to the compiler
    ├── TablaSimbolos.java
    ├── analizadorLexico/       # Lexical analyzer
    ├── analizadorSintactico/   # Syntax analyzer and transition table (JSON)
    ├── analizadorSemantico/    # Grammar and semantic actions
    └── errores/                # Error catalog and error manager
```

## Author

**Edwin David Morales Guevara** ([EDMG115](https://github.com/EDMG115))
