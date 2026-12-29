# NotNot documentation

This folder holds the documentation for the **NotNot** language (`file.not`), the capstone project for the course *Lenguajes y Autómatas II* (Languages and Automata II).

| File | Contents |
|---|---|
| `ManualNotNot.pdf` | Description, rationale and design of the language: alphabet, keywords, identifiers, operators, deterministic finite automaton and transition table of the lexical analyzer. In Spanish. |
| `notnot.pdf` | General grammar with semantic rules, the SLR item sets (states), FIRST and FOLLOW sets, and the list of terminal and non-terminal symbols. In Spanish. |
| `README.md` | This document: an overview of how the compiler works, the user manual, the grammar and an example program. |

## Contents

1. [What is NotNot?](#what-is-notnot)
2. [How the compiler works](#how-the-compiler-works)
3. [User manual](#user-manual)
4. [Grammar](#grammar)
5. [SLR parser](#slr-parser)
6. [Example program](#example-program)

---

## What is NotNot?

NotNot is an educational programming language in Spanish. It follows the functional paradigm in a semi-functional variant, meaning variables can be redefined. It has few keywords, all in uppercase, and is meant as practice before moving on to functional languages such as Haskell, Elixir, Erlang, Clojure, F# or OCaml.

The compiler is written in Java and includes a graphical editor built with Swing.

## How the compiler works

Code goes through three stages. Each one reports its errors to `GestorErrores` (the error manager). If a stage finds errors, the later stages don't run.

```text
 source code
      │
      ▼
┌─────────────────────┐   analizadorLexico/AnalizadorLexico.java
│ 1. Lexical          │   Turns the text into tokens (VARIABLE, METODO,
│    analysis         │   NUMERO, STRING, OPERADOR, ...). Runs live
└─────────────────────┘   while you type.
      │ tokens
      ▼
┌─────────────────────┐   analizadorSintactico/AnalizadorSintactico.java
│ 2. Syntax analysis  │   SLR parser driven by TablaTransiciones.json.
│    (SLR)            │   Shifts (Dn) and reduces (Rn) using two stacks:
└─────────────────────┘   one of states and one of attributes.
      │ on every reduction
      ▼
┌─────────────────────┐   analizadorSemantico/AnalizadorSemantico.java
│ 3. Semantic         │   Runs the semantic action of the reduced
│    analysis         │   production (AccionesSemanticas.java): types,
└─────────────────────┘   symbol table, scopes, evaluation and SPIFF.
```

Semantic analysis is not a separate pass: it happens **during** syntax analysis, each time the parser reduces a production. The productions are read from `Gramatica.json` in order, so the table action `Rn` corresponds to production number *n* of the [grammar](#grammar).

| File | Role |
|---|---|
| `Principal.java` | Entry point: creates the window and the controller. |
| `vista/Ventana.java` | Graphical interface: editor, console and tables. |
| `codigo/Controlador.java` | Connects the interface to the three compiler stages. |
| `codigo/TablaSimbolos.java` | Declared variables and methods, with their scopes. |
| `codigo/analizadorLexico/Defs.java` | Keywords and character patterns. |
| `codigo/analizadorSintactico/TablaTransiciones.json` | ACTION/GOTO table of the SLR parser. |
| `codigo/analizadorSintactico/modificaciones_tabla_transiciones.txt` | Log of fixes made to the table. |
| `codigo/analizadorSemantico/Gramatica.json` | Grammar productions, in the order the table uses. |
| `codigo/errores/CatalogoErrores.java` | Every error message, with its code and suggestion. |

---

## User manual

### Running the program

From the repository root, with JDK 20 or later and Maven:

```bash
mvn compile exec:java
```

You can also open the folder as a Maven project in NetBeans and run `Principal.java`.

### The window

The interface is in Spanish; each control's label is shown with its meaning.

| Control | What it does |
|---|---|
| Editor | Writing area with line numbers and syntax highlighting. Lexical analysis runs again whenever you stop typing. |
| **Analizar Código** (Analyze code) | Runs all three stages and shows the result in the console. |
| **Cargar Ejemplo** (Load example) | Replaces the editor contents with an example program that uses the whole language. |
| **Copiar** (Copy) | Copies all the code in the editor to the clipboard. |
| **Ver Tabla de Símbolos** (Symbol table) | Shows every token found by the lexical analyzer (type and value). |
| **Ver Tabla de Comprobación** (Check table) | Shows the syntax analysis step by step: stack, remaining input and action (`Dn`, `Rn`, `OK` or `ERROR`). |
| **+** / **−** | Increase or decrease the font size. |
| Console | Shows `SPIFF` output, the error summary, and «Compilación exitosa :)» (compiled successfully) when there are no errors. |

Errors are underlined in the editor. Hover over one to see its stage, code, message and a suggestion.

### Program structure

Every program goes between `INICIO {` and `} FIN`. Includes, if any, come first:

```text
INICIO {
    INCLUYE {'file', 'library'}

    #- statements -#
} FIN
```

A program can contain only three kinds of statements: **assignments**, **method definitions** and **method calls**. Conditionals (`DONDE`) can only appear inside a method body.

### Lexical elements

| Element | Rule | Examples |
|---|---|---|
| Variable | Starts with `_` | `_FOO`, `_BAR`, `_VAR` |
| Method | Ends with `_` | `SIXSEVEN_`, `CALC_` |
| Number | Digits, with an optional decimal part and optional `^^` exponent | `67`, `19.0`, `1^^10`, `2.5^^+3` |
| String | Between single quotes | `'cadena'` |
| Boolean | `true` or `false` | `true` |
| Null | `null` | `null` |
| Comment | Between `#-` and `-#`; can span several lines | `#- comment -#` |

**Keywords:** `INICIO` (start), `FIN` (end), `INCLUYE` (include), `SEND` (return), `DONDE` (if), `ENCASO` (else if), `SINO` (else), `AND`, `OR`, `NOT`.
**Built-in method:** `SPIFF` (print).

### Operators

| Kind | Operators |
|---|---|
| Assignment | `:` |
| Arithmetic | `+` `-` `*` `/` |
| Relational | `<` `>` `<=` `>=` `=` |
| Logical | `AND` `OR` `NOT` |
| Grouping | `( )` for arithmetic expressions, `[ ]` for conditions |

Precedence, from lowest to highest: `OR` → `AND` → `NOT` → relational → `+ -` → `* /`.

### Statements

| Statement | Syntax |
|---|---|
| Assignment | `_TOTAL: 5;` |
| Reassignment | `_TOTAL: _TOTAL + 1;` (must keep the same type) |
| Method definition | `NAME_(_PARAM){ ... SEND value; }` |
| Method call | `NAME_(_ARG);` |
| Print | `SPIFF(value);` |
| Conditional | `DONDE[cond]{ ... } ENCASO[cond]{ ... } SINO { ... }` |

- Every method ends with `SEND value;`, which is its return value.
- In a conditional, `ENCASO` is optional and can repeat; `SINO` is required.
- A call can be used inside an expression: `SPIFF(SALUDO_());`.

### Types

| Type | Values | Allowed operations |
|---|---|---|
| `num` | Numbers | `+ - * /` and all comparisons |
| `cad` | Strings | `+` (concatenation) and the `=` comparison |
| `bool` | `true`, `false` and the results of comparisons | `AND`, `OR`, `NOT` |
| `null` | `null` | Can be assigned to any variable |

### Errors

The compiler's messages are in Spanish; this table describes what causes each one.

| Code | Stage | Cause |
|---|---|---|
| L001 | Lexical | Unrecognized character. |
| L002 | Lexical | String without a closing quote. |
| L003 | Lexical | `#-` comment not closed with `-#`. |
| L004 | Lexical | Stray `#` that doesn't open a comment. |
| L005 | Lexical | Malformed number. |
| L006 | Lexical | Decimal with no digits after the point. |
| L007 | Lexical | `^^` exponent with no digits. |
| L008 | Lexical | Identifier that neither starts nor ends with `_`. |
| S001 | Syntax | Unexpected token (the message lists the expected ones). |
| S002 | Syntax | Unexpected end of file (missing `}` or `FIN`). |
| E001 | Semantic | Variable redeclared in the same scope. |
| E002 | Semantic | Undeclared identifier. |
| E003 | Semantic | Arithmetic operator between incompatible types. |
| E004 | Semantic | Logical operator with non-boolean operands. |
| E005 | Semantic | `DONDE` or `ENCASO` condition that isn't boolean. |
| E006 | Semantic | Method defined twice. |
| E007 | Semantic | Arguments that don't match the method's parameters. |
| E008 | Semantic | Invalid comparison between types. |
| E009 | Semantic | Reassignment with a type different from the original. |
| E010 | Semantic | Division by zero. |

---

## Grammar

The general grammar, as it appears in `Gramatica.json` and `notnot.pdf`. The numbering is the one the `Rn` actions of the SLR table use. `ε` is the empty string.

```text
 1  S → INICIO { A } FIN
 2  A → INCLUYE { I } C
 3  A → C
 4  I → cad , I
 5  I → cad
 6  C → N C
 7  C → ε
 8  N → V
 9  N → M
10  N → Y
11  V → K : E ;
12  E → P
13  P → P OR Q
14  P → Q
15  Q → Q AND B
16  Q → B
17  B → NOT B
18  B → R H
19  B → [ P ]
20  H → G R
21  H → ε
22  G → <
23  G → >
24  G → <=
25  G → >=
26  G → =
27  R → R + T
28  R → R - T
29  R → T
30  T → T * F
31  T → T / F
32  T → F
33  F → K O
34  F → num
35  F → cad
36  F → bool
37  F → null
38  F → ( E )
39  O → ( Z )
40  O → ε
41  Z → E W
42  Z → ε
43  W → , E W
44  W → ε
45  Y → K ( Z ) ;
46  M → K ( Z ) { J SEND X }
47  J → N J
48  J → D J
49  J → ε
50  D → DONDE [ P ] { J } U SINO { J }
51  U → ENCASO [ P ] { J } U
52  U → ε
53  K → id
54  X → E ;
```

### Non-terminal symbols

| Symbol | Meaning |
|---|---|
| `S` | Program |
| `A` | Program body (with or without `INCLUYE`) |
| `I` | List of included files |
| `C` | List of program statements |
| `N` | Statement: assignment, method or call |
| `V` | Assignment |
| `E` | Expression |
| `P` | Disjunction (`OR`) |
| `Q` | Conjunction (`AND`) |
| `B` | Negation, comparison or bracketed condition |
| `H` | Optional relational part of a comparison |
| `G` | Relational operator |
| `R` | Addition and subtraction |
| `T` | Multiplication and division |
| `F` | Factor: identifier, literal or parenthesized expression |
| `O` | Optional arguments of a call inside an expression |
| `Z` | Argument list (may be empty) |
| `W` | Rest of the argument list |
| `Y` | Method call as a statement |
| `M` | Method definition |
| `J` | Body of a method or of a conditional branch |
| `D` | `DONDE` conditional |
| `U` | `ENCASO` branches |
| `K` | Identifier |
| `X` | Return value of `SEND` |

### Terminal symbols

`INICIO` `FIN` `INCLUYE` `SEND` `DONDE` `ENCASO` `SINO` `AND` `OR` `NOT` `{` `}` `[` `]` `(` `)` `,` `:` `;` `<` `>` `<=` `>=` `=` `+` `-` `*` `/` `id` `num` `cad` `bool` `null`

The lexical analyzer maps tokens to the generic terminals like this:

| Lexical token | Terminal |
|---|---|
| `VARIABLE`, `METODO` (including `SPIFF`) | `id` |
| `NUMERO` | `num` |
| `STRING` | `cad` |
| `BOOLEANO` | `bool` |
| Keywords, operators and delimiters | Their own text |
| End of input | `$` |

---

## SLR parser

### FIRST and FOLLOW sets

| NT | FIRST | FOLLOW |
|---|---|---|
| S | `INICIO` | `$` |
| A | `INCLUYE` `id` ε | `}` |
| I | `cad` | `}` |
| C | `id` ε | `}` |
| N | `id` | `id` `}` `DONDE` `SEND` |
| V | `id` | `id` `}` `DONDE` `SEND` |
| E | `NOT` `id` `num` `cad` `bool` `null` `(` `[` | `;` `)` `,` |
| P | `NOT` `id` `num` `cad` `bool` `null` `(` `[` | `OR` `]` `;` `)` `,` |
| Q | `NOT` `id` `num` `cad` `bool` `null` `(` `[` | `AND` `OR` `]` `;` `)` `,` |
| B | `NOT` `id` `num` `cad` `bool` `null` `(` `[` | `AND` `OR` `]` `;` `)` `,` |
| H | `<` `>` `<=` `>=` `=` ε | `AND` `OR` `]` `;` `)` `,` |
| G | `<` `>` `<=` `>=` `=` | `id` `num` `cad` `bool` `null` `(` |
| R | `id` `num` `cad` `bool` `null` `(` | `+` `-` `<` `>` `<=` `>=` `=` `AND` `OR` `]` `;` `)` `,` |
| T | `id` `num` `cad` `bool` `null` `(` | `*` `/` `+` `-` `<` `>` `<=` `>=` `=` `AND` `OR` `]` `;` `)` `,` |
| F | `id` `num` `cad` `bool` `null` `(` | `*` `/` `+` `-` `<` `>` `<=` `>=` `=` `AND` `OR` `]` `;` `)` `,` |
| O | `(` ε | `*` `/` `+` `-` `<` `>` `<=` `>=` `=` `AND` `OR` `]` `;` `)` `,` |
| Z | `NOT` `id` `num` `cad` `bool` `null` `(` `[` ε | `)` |
| W | `,` ε | `)` |
| Y | `id` | `id` `}` `DONDE` `SEND` |
| M | `id` | `id` `}` `DONDE` `SEND` |
| J | `id` `DONDE` ε | `SEND` `}` |
| D | `DONDE` | `id` `DONDE` `SEND` `}` |
| U | `ENCASO` ε | `SINO` |
| K | `id` | `:` `(` `*` `/` `+` `-` `<` `>` `<=` `>=` `=` `AND` `OR` `]` `;` `)` `,` |
| X | `NOT` `id` `num` `cad` `bool` `null` `(` `[` | `}` |

### States

The canonical collection has 116 states, from `q0` to `q115`. The initial state is `q0`, with the item `S' → • S`, and the input is accepted in `q1` (`S' → S •`). The full collection of items is in `notnot.pdf`, section 2 ("ASA SLR").

### Transition table

`TablaTransiciones.json` is a list of rows, one per state. The `""` key holds the state's name and every other key is a symbol:

| Cell value | Meaning |
|---|---|
| `Dn` under a terminal | Shift: push the token and go to state `qn`. |
| `Rn` under a terminal | Reduce by production *n* of the grammar and run its semantic action. |
| `n` under a non-terminal | GOTO: the state to move to after reducing to that non-terminal. |
| `OK` | Accept the input. |
| `ε` column | Default action when the current token has no entry in the state. Used for empty productions. |
| Empty | Syntax error: S001 or S002 is reported, listing the expected terminals. |

Manual fixes made to the table are logged in `codigo/analizadorSintactico/modificaciones_tabla_transiciones.txt`.

---

## Example program

This program walks through the elements of the language: an include, comments, variables of each type, a method and a call to it, the conditional, operations, and printing with `SPIFF`.

```text
INICIO
INCLUYE 'archivo' #- import  --#

#-
comentario
multi
linea
-#

#-
FERNANDO IVAN DELGADO JIMÉNEZ     23550321
CARLOS VILLALOBOS GONZÁLEZ         23550322
EDWIN DAVID MORALES GUEVARA         23550323
OSCAR ALEJANDRO MURGUÍA CHÁVEZ     23550352
ALBERTO JEREMOTH MAYEN PALMA     23550327
CARLOS ALBERTO CERDA ALTAMIRANO     23550348
-#

_FOO: 67;   #- num      -#
_BAR: 'cadena'; #- string   -#
_BAZ: 19.0; #- long     -#

#-  definicion de metodo    -#
SIXSEVEN_(_VAR){


ENVIAR _VAR
}

#- llamada al metodo -#
SIXSEVEN_(_FOO)

#-condicional -#
DONDE(_FOO = _BAR){

} ENCASO(){

}SINO{

}

#- operaciones  -#
_FOO, _BAR : 67;   #- doble asignacion -#
_FOO : 70 - _BAR;  #- operaciones -#
_FOO : 1^^10;   #- exponencial 1×10^10 -#

SPIFF( _FOO +_BAR ); #- print  -#

FIN
```

> **Note:** this example uses the syntax of the language's original design (`ManualNotNot.pdf`). The compiler's current grammar differs in these places:
>
> | In the example | In the current grammar |
> |---|---|
> | `INICIO` … `FIN` | `INICIO {` … `} FIN` |
> | `INCLUYE 'archivo'` | `INCLUYE {'archivo'}` |
> | `ENVIAR _VAR` | `SEND _VAR;` |
> | `SIXSEVEN_(_FOO)` | `SIXSEVEN_(_FOO);` |
> | `DONDE(...)` / `ENCASO()` | `DONDE[...]` / `ENCASO[...]`, always with a condition |
> | `DONDE` at the top level | Only inside a method body |
> | `_FOO, _BAR : 67;` | One assignment per statement: `_FOO: 67;` `_BAR: 67;` |
>
> Also, the semantic analyzer doesn't allow mixing `num` and `cad` with `=`, `-` and `+`, and for now it only evaluates whole numbers, even though the lexer recognizes `19.0` and `1^^10`.
