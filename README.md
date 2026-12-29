# Not-not

Lenguaje de programación educativo con editor integrado, hecho en **Java** con **Swing** como proyecto de Lenguajes y Autómatas II.

## Características

- Editor con números de línea, coloreado de sintaxis y tamaño de letra ajustable.
- Análisis léxico en vivo mientras escribes.
- Análisis sintáctico y semántico al ejecutar.
- Errores marcados en el código, con explicación al pasar el cursor.
- Tabla de símbolos (tokens) y tabla de comprobación sintáctica.
- Consola de salida y código de ejemplo incluido.

## Requisitos

- [JDK](https://adoptium.net/) 20 o superior
- [Apache Maven](https://maven.apache.org/download.cgi) 3.8 o superior
- Git

## Instalación

1. Clona el repositorio:

   ```bash
   git clone https://github.com/EDMG115/LyAII-Proyecto.git
   cd LyAII-Proyecto
   ```

2. Comprueba las versiones:

   ```bash
   java -version
   mvn -version
   ```

3. Compila y ejecuta:

   ```bash
   mvn compile exec:java "-Dexec.mainClass=Principal"
   ```

También puedes abrir la carpeta como proyecto Maven en **NetBeans** y ejecutar `Principal.java`.

## El lenguaje

Todo programa va entre `INICIO {` y `} FIN`.

```text
INICIO {
    #- Variables -#
    _A: 10;
    _B: 20;

    #- Método con condicional -#
    MAYOR_() {
        DONDE[_A > _B]{
            _RES: _A;
        } SINO {
            _RES: _B;
        }
        SEND _RES;
    }

    SPIFF('El mayor es:');
    SPIFF(MAYOR_());
} FIN
```

| Elemento | Sintaxis |
|---|---|
| Variable | Empieza con `_`: `_TOTAL: 5;` |
| Método | Termina con `_`: `SALUDO_(){ ... SEND valor; }` |
| Imprimir | `SPIFF(valor);` |
| Condicional | `DONDE[...]{ } ENCASO[...]{ } SINO { }` (`SINO` es obligatorio) |
| Retorno | `SEND valor;` |
| Inclusiones | `INCLUYE {'archivo', 'libreria'}` |
| Comentario | `#- texto -#` |
| Tipos de valor | Números, cadenas (`'texto'`), `true`, `false`, `null` |
| Aritméticos | `+` `-` `*` `/` |
| Relacionales | `<` `>` `<=` `>=` `=` |
| Lógicos | `AND` `OR` `NOT` |

## Estructura

```text
src/main/java/
├── Principal.java              # Punto de entrada
├── vista/Ventana.java          # Interfaz gráfica
└── codigo/
    ├── Controlador.java        # Une la interfaz con el compilador
    ├── TablaSimbolos.java
    ├── analizadorLexico/
    ├── analizadorSintactico/   # Tabla de transiciones (JSON)
    ├── analizadorSemantico/    # Gramática y acciones semánticas
    └── errores/                # Catálogo y gestor de errores
```

## Autor

**Edwin David Morales Guevara** ([EDMG115](https://github.com/EDMG115))
