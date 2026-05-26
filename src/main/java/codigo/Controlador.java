package codigo;

/**
 *
 * @author edwin
 */
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import javax.swing.Timer;

import codigo.analizadorLexico.AnalizadorLexico;
import codigo.analizadorLexico.AnalizadorLexico.Token;
import codigo.analizadorSemantico.AnalizadorSemantico;
import codigo.analizadorSintactico.AnalizadorSintactico;
import vista.Ventana;

public class Controlador {

    private Ventana vista;
    private AnalizadorLexico analizador;
    private Timer timer;

    public Controlador(Ventana vista, AnalizadorLexico analizador) {
        this.vista = vista;
        this.analizador = analizador;
        asignarEventos();
    }

    private void asignarEventos() {

        timer = new Timer(400, e -> {
            analizadorLexico();
        });
        timer.setRepeats(false); // importante: solo una vez

        vista.getAreaEscritura().getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                timer.restart();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                timer.restart();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                timer.restart();
            }
        });

        // --- NAVEGACIÓN ---
        vista.getBtnVerTabla().addActionListener(e -> {
            vista.getCardLayout().show(vista.getPanelCards(), "TABLA");
        });

        vista.getBtnVolverEditor().addActionListener(e -> {
            vista.getCardLayout().show(vista.getPanelCards(), "EDITOR");
        });

        // ANALIZADOR SINTACTICO
        vista.getBtnEjecutar().addActionListener(e -> {
            analizadorLexico();
            vista.printConsola("Ejecutando...");
            ejecutarCompilacion();
            vista.printConsola("da clic para ver la tabla de símbolos");
        });

        // --- ACCIONES EXTRAS ---
        vista.getBtnEjemplo().addActionListener(e -> {
            String codigoEjemplo = "INICIO {\n"
                    + "INCLUYE {'archivo', 'libreria', 'sistema'}\n\n"

                    + "#-\n"
                    + "comentario\n"
                    + "multilinea\n"
                    + "de prueba\n"
                    + "-#\n\n"

                    + "#- variables y asignaciones -#\n"
                    + "_A: 10;\n"
                    + "_B: 20;\n"
                    + "_C: 5;\n"
                    + "_BOOL: true;\n"
                    + "_CAD: 'texto';\n"
                    + "_NULO: null;\n\n"

                    + "#- operaciones aritmeticas -#\n"
                    + "_SUMA: _A + _B;\n"
                    + "_RESTA: _A - _C;\n"
                    + "_MULT: _A * _B;\n"
                    + "_DIV: _B / _C;\n"
                    + "_COMPLEJO: (_A + _B) * (_C - 2);\n\n"

                    + "#- operaciones relacionales -#\n"
                    + "_REL1: _A < _B;\n"
                    + "_REL2: _A > _C;\n"
                    + "_REL3: _A <= _B;\n"
                    + "_REL4: _B >= _A;\n"
                    + "_REL5: _A = _A;\n\n"

                    + "#- operaciones logicas -#\n"
                    + "_LOG1: true AND false;\n"
                    + "_LOG2: true OR false;\n"
                    + "_LOG3: NOT false;\n"
                    + "_LOG4: (_A < _B) AND (_B > _C);\n"
                    + "_LOG5: (_A = _A) OR false;\n\n"

                    + "#- metodo sin parametros -#\n"
                    + "_SALUDO(){\n"
                    + "_TMP: 100;\n"
                    + "SEND _TMP;\n"
                    + "}\n\n"

                    + "#- metodo con parametros y condicionales -#\n"
                    + "_PROCESAR(_A, _B){\n"
                    + "_X: _A + _B;\n"

                    + "DONDE[_A < _B]{\n"
                    + "_RES: _A + _B;\n"
                    + "} ENCASO[_A = _B]{\n"
                    + "_RES: _A * _B;\n"
                    + "} ENCASO[_A > _B]{\n"
                    + "_RES: _A - _B;\n"
                    + "} SINO{\n"
                    + "_RES: 0;\n"
                    + "}\n"

                    + "SEND _RES;\n"
                    + "}\n\n"

                    + "#- llamadas a funciones -#\n"
                    + "_SALUDO();\n"
                    + "_PROCESAR(_A, _B);\n"
                    + "_RESULTADO: _PROCESAR(5, 10);\n\n"

                    + "#- expresiones complejas -#\n"
                    + "_FINAL: ((_A + _B) * (_C + 3)) / 2;\n"
                    + "_CHECK: NOT ((_A > _B) OR false);\n\n"

                    + "} FIN";
            vista.getAreaEscritura().setText(codigoEjemplo);
            vista.printConsola("Código de ejemplo cargado.");
        });

        vista.getBtnCopiar().addActionListener(e -> {
            vista.getAreaEscritura().selectAll();
            vista.getAreaEscritura().copy();
            vista.printConsola("Codigo copiado.");
        });
    }

    private void analizadorLexico() {
        String texto = vista.getAreaEscritura().getText();
        ArrayList<AnalizadorLexico.Token> tokens = analizador.analizar(texto);

        // Limpiar tabla
        vista.getModeloTabla().setRowCount(0);

        // Llenar tabla y consola
        for (AnalizadorLexico.Token t : tokens) {
            vista.getModeloTabla().addRow(new Object[] { t.tipo, t.valor });
        }

        vista.colorearCodigo(tokens);
    }

    private void ejecutarCompilacion() {

        String texto = vista.getAreaEscritura().getText();

        // 1. Léxico
        ArrayList<Token> tokens = analizador.analizar(texto);

        // 2. Semántico
        AnalizadorSemantico semantico = new AnalizadorSemantico();

        // 3. Sintáctico
        AnalizadorSintactico sintactico = new AnalizadorSintactico(tokens, semantico);

        boolean hayError = sintactico.analizar();

        // Imprimir todos los mensajes semánticos
        for (String msg : sintactico.getMensajes()) {
            vista.printConsola(msg);
        }

        // Mensaje final
        if (hayError) {
            vista.printConsola(sintactico.getpilaSemantica()); // el error sintáctico
        } else {
            vista.printConsola("Compilación exitosa :)");
        }

    }
}
