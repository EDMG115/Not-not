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
                    + "INCLUYE {'archivo', 'hola'} #- import -#\n\n"
                    + "#-\n"
                    + "comentario\n"
                    + "multi\n"
                    + "linea\n"
                    + "-#\n\n"
                    + "#- comentarios -#\n\n"
                    + "_FOO: 67;\t#- num -#\n"
                    + "_BAR: 'fent';\t#- string -#\n"
                    + "_BAZ: 19.0;\t#- long -#\n\n"
                    + "#- definicion de metodo -#\n"
                    + "SIXSEVEN_(_VAR){\n\n"
                    //se aniadio ";" porque se requiere
                    + "SEND _VAR;\n"
                    + "}\n\n"
                    + "#- llamada al metodo -#\n"
                    + "SIXSEVEN_(_FOO);\n\n"
                    + "#- condicional -#\n"
                    + "DONDE(_FOO = _BAR){  \n\n"
                    //condicion agregada porque no funciona sin ella, es obligatoria
                    + "} ENCASO(_FOO = _BAR){\n\n"
                    + "}SINO{\n\n"
                    + "}\n\n"
                    + "#- operaciones -#\n"
                    + "_FOO : 67;   #- doble asignacion -#\n"
                    + "_FOO : 70 - _BAR;  #- operaciones -#\n"
                    + "_FOO : 1^^10;\t#- exponencial 1x10^10 -#\n\n"
                    + "SPIFF( FOO + BAR ); #- print -#\n\n"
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
            vista.getModeloTabla().addRow(new Object[]{t.tipo, t.valor});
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
