package codigo;

/**
 *
 * @author edwin
 */

import java.awt.Font;
import java.util.ArrayList;
import javax.swing.Timer;

import codigo.analizadorLexico.AnalizadorLexico;
import codigo.analizadorLexico.AnalizadorLexico.Token;
import codigo.analizadorSemantico.AnalizadorSemantico;
import codigo.analizadorSintactico.AnalizadorSintactico;
import codigo.errores.GestorErrores;
import vista.Ventana;

public class Controlador {

    private Ventana vista;
    private AnalizadorLexico analizador;
    private Timer timer;

    // NUEVO: Variable para controlar el tamaño de la fuente desde el controlador
    private int tamanioFuenteActual = 16;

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
                // No reiniciar: este evento lo dispara el propio setCharacterAttributes
            }
        });

        // --- NAVEGACIÓN ---
        vista.getBtnVerTabla().addActionListener(e -> {
            vista.getCardLayout().show(vista.getPanelCards(), "TABLA");
        });

        vista.getBtnVolverEditor().addActionListener(e -> {
            vista.getCardLayout().show(vista.getPanelCards(), "EDITOR");
        });

        // --- TABLA COMPROBACIÓN

        vista.getBtnVerTabla().addActionListener(e -> {
            vista.getCardLayout().show(vista.getPanelCards(), "TABLA");
        });

        vista.getBtnVerTablaComprobacion().addActionListener(e -> {
            vista.getCardLayout().show(vista.getPanelCards(), "COMPROBACION");
        });

        vista.getBtnVolverEditor().addActionListener(e -> {
            vista.getCardLayout().show(vista.getPanelCards(), "EDITOR");
        });

        vista.getBtnVolverComprobacion().addActionListener(e -> {
            vista.getCardLayout().show(vista.getPanelCards(), "EDITOR");
        });

        vista.getBtnAumentarFuente().addActionListener(e -> cambiarTamanoFuente(2));
        vista.getBtnDisminuirFuente().addActionListener(e -> cambiarTamanoFuente(-2));

        // ANALIZADOR SINTACTICO
        vista.getBtnEjecutar().addActionListener(e -> {
            analizadorLexico();
            vista.printConsola("Ejecutando...");
            ejecutarCompilacion();
            vista.printConsola("da clic para ver la tabla de símbolos");
        });

        // --- ACCIONES EXTRAS ---
        vista.getBtnEjemplo().addActionListener(e -> {
            String codigoEjemplo = """
                    INICIO {

                    INCLUYE {'archivo', 'libreria', 'sistema'}

                    #-
                    comentario
                    multilinea
                    de prueba
                    -#

                    #- variables y asignaciones -#
                    _A: 10;
                    _B: 20;
                    _C: 5;
                    _BOOL: true;
                    _CAD: 'texto';
                    _null: null;

                    #- operaciones aritmeticas -#
                    _SUMA: _A + _B;
                    _RESTA: _A - _C;
                    _MULT: _A * _B;
                    _DIV: _B / _C;
                    _COMPLEJO: (_A + _B) * (_C - 2);

                    #- operaciones relacionales -#
                    _REL1: _A < _B;
                    _REL2: _A > _C;
                    _REL3: _A <= _B;
                    _REL4: _B >= _A;
                    _REL5: _A = _A;


                    #- operaciones logicas -#
                    _LOG1: true AND false;
                    _LOG2: true OR false;
                    _LOG3: NOT false;
                    _LOG4: (_A < _B) AND (_B > _C);
                    _LOG5: (_A = _A) OR false;

                    #- metodo sin parametros -#
                    SALUDO_(){
                       _TMP: 100;
                       SEND _TMP;
                    }

                    #- metodo con parametros y condicionales -#
                    PROCESAR_(_A, _B) {
                        _X: _A + _B;

                        DONDE[_A < _B]{
                            _RES: _A + _B;
                        } ENCASO[_A = _B]{
                            _RES: _A * _B;
                        } ENCASO[_A > _B]{
                            _RES: _A - _B;
                        } SINO {
                            _RES: 0;
                        }

                        SEND _RES;
                    }

                    #- llamadas a funciones -#
                    SALUDO_();
                    PROCESAR_(_A, _B);

                    _RESULTADO: _PROCESAR(5, 10);

                    #- expresiones complejas -#
                    _FINAL: ((_A + _B) * (_C + 3)) / 2;
                    _CHECK: NOT ((_A > _B) OR false);

                    } FIN
                    """;
            vista.getAreaEscritura().setText(codigoEjemplo);
            vista.printConsola("Código de ejemplo cargado.");
        });

        vista.getBtnCopiar().addActionListener(e -> {
            vista.getAreaEscritura().selectAll();
            vista.getAreaEscritura().copy();
            vista.printConsola("Codigo copiado.");
        });
    }

    private void cambiarTamanoFuente(int cambio) {
        tamanioFuenteActual += cambio;

        // Limites
        if (tamanioFuenteActual < 8)
            tamanioFuenteActual = 8;
        if (tamanioFuenteActual > 48)
            tamanioFuenteActual = 48;

        Font fuenteCodigo = new Font("Consolas", Font.PLAIN, tamanioFuenteActual);

        vista.getAreaEscritura().setFont(fuenteCodigo);
        vista.getAreaNumeros().setFont(fuenteCodigo);
        vista.getConsola().setFont(fuenteCodigo);

        vista.getAreaEscritura().revalidate();
        vista.getAreaNumeros().revalidate();
        vista.getAreaEscritura().repaint();
        vista.getAreaNumeros().repaint();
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


        GestorErrores gestor = new GestorErrores();

        // 1. Lexico
        analizador.setGestor(gestor);
        ArrayList<Token> tokens = analizador.analizar(texto);

        if (!gestor.hayErrores()) {
            // 2. Semántico
            AnalizadorSemantico semantico = new AnalizadorSemantico();
            semantico.setGestor(gestor);

            // 3. Sintáctico (se detiene en el primer error sintáctico o semántico)
            AnalizadorSintactico sintactico = new AnalizadorSintactico(tokens, semantico);
            sintactico.setGestor(gestor);

            sintactico.analizar();

            // Mensajes informativos del semántico (no errores)
            for (String msg : sintactico.getMensajes()) {
                vista.printConsola(msg);
            }
        }

        // Volcar el error (a lo sumo uno) en la consola
        if (gestor.hayErrores()) {
            for (String linea : gestor.formatear()) {
                vista.printConsola(linea);
            }
            vista.printConsola(gestor.resumen());
        } else {
            vista.printConsola("Compilacion exitosa :)");
        }
    }
}