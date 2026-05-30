package codigo;

/**
 *
 * @author edwin
 */

import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Timer;

import codigo.analizadorLexico.AnalizadorLexico;
import codigo.analizadorLexico.AnalizadorLexico.Token;
import codigo.analizadorSemantico.AnalizadorSemantico;
import codigo.analizadorSintactico.AnalizadorSintactico;
import codigo.analizadorSintactico.AnalizadorSintactico.PasoComprobacion;
import codigo.errores.ErrorCompilacion;
import codigo.errores.GestorErrores;
import vista.Ventana;

public class Controlador {

    private final Ventana vista;
    private final AnalizadorLexico analizador;
    private Timer timerEnVivo;

    private int tamanioFuenteActual = 16;

    public Controlador(Ventana vista, AnalizadorLexico analizador) {
        this.vista     = vista;
        this.analizador = analizador;
        asignarEventos();
    }

    private void asignarEventos() {

        timerEnVivo = new Timer(400, e -> analisisEnVivo());
        timerEnVivo.setRepeats(false);

        vista.getAreaEscritura().getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
                    @Override public void insertUpdate(javax.swing.event.DocumentEvent e)  { timerEnVivo.restart(); }
                    @Override public void removeUpdate(javax.swing.event.DocumentEvent e)  { timerEnVivo.restart(); }
                    @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { /* no reiniciar */ }
                });

        vista.getBtnVerTabla().addActionListener(e ->
                vista.getCardLayout().show(vista.getPanelCards(), "TABLA"));

        vista.getBtnVerTablaComprobacion().addActionListener(e ->
                vista.getCardLayout().show(vista.getPanelCards(), "COMPROBACION"));

        vista.getBtnVolverEditor().addActionListener(e ->
                vista.getCardLayout().show(vista.getPanelCards(), "EDITOR"));

        vista.getBtnVolverComprobacion().addActionListener(e ->
                vista.getCardLayout().show(vista.getPanelCards(), "EDITOR"));

        vista.getBtnAumentarFuente().addActionListener(e  -> cambiarTamanoFuente( 2));
        vista.getBtnDisminuirFuente().addActionListener(e -> cambiarTamanoFuente(-2));

        vista.getBtnEjecutar().addActionListener(e -> {
            timerEnVivo.stop();
            compilacionCompleta();
        });

        vista.getBtnEjemplo().addActionListener(e -> {
            String codigoEjemplo = """
                    INICIO {

                    INCLUYE {'archivo', 'libreria', 'ejemplo'}

                    #-
                    Para visualizar 
                    los errores 
                    pasar el 
                    mouse por encima
                    -#
                    #-
                    Para visualizar 
                    proceso lexico 
                    pulsar boton 
                    ver tabla de simbolos 
                    -#
                    #-
                    Para visualizar 
                    proceso sintactico 
                    pulsar boton 
                    ver tabla de comprobacion
                    -#

                    #- variables y asignaciones -#
                    _A: 10;
                    _B: 20;
                    _C: 5;
                    _BOOL: true;
                    _CAD: 'texto';
                    _null: null;

                    SPIFF('Escribiendo el valor de A:');
                    SPIFF(_A);

                    #- operaciones aritmeticas -#
                    _SUMA: _A + _B;
                    _RESTA: _A - _C;
                    _MULT: _A * _B;
                    _DIV: _B / _C;
                    _COMPLEJO: (_A + _B) * (_C - 2);

                    SPIFF('Escribiendo el valor de SUMA:');
                    SPIFF(_SUMA);

                    #- operaciones relacionales -#
                    _REL1: _A < _B;
                    _REL2: _A > _C;
                    _REL3: _A <= _B;
                    _REL4: _B >= _A;
                    _REL5: _A = _A;

                    SPIFF('Escribiendo el valor de REL1:');
                    SPIFF(_REL1);
                    #- operaciones logicas -#
                    _LOG1: true AND false;
                    _LOG2: true OR false;
                    _LOG3: NOT false;
                    _LOG4: (_A < _B) AND (_B > _C);
                    _LOG5: (_A = _A) OR false;

                    SPIFF('Escribiendo el valor de');
                    SPIFF(_LOG1);

                    #- metodo sin parametros -#
                    SALUDO_(){
                       _TMP: 100;
                       SEND _TMP;
                    }

                    SPIFF('Escribiendo el valor de Saludo');
                    SPIFF(SALUDO_());

                    #- metodo con parametros y condicionales -#
                    PROCESAR_() {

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

                    SPIFF('Escribiendo el valor de Procesar:');
                    SPIFF(PROCESAR_());

                    #- expresiones complejas -#
                    _FINAL: ((_A + _B) * (_C + 3)) / 2;
                    _CHECK: NOT ((_A > _B) OR false);

                    SPIFF('Escribiendo el valor FINAL');
                    SPIFF(_FINAL);

                    } FIN
                    """;
            vista.getAreaEscritura().setText(codigoEjemplo);
            vista.printConsola("Código de ejemplo cargado.");
        });

        vista.getBtnCopiar().addActionListener(e -> {
            vista.getAreaEscritura().selectAll();
            vista.getAreaEscritura().copy();
            vista.printConsola("Código copiado.");
        });
    }

    private void analisisEnVivo() {
        String texto = vista.getAreaEscritura().getText();

        GestorErrores gestor = new GestorErrores();
        analizador.setGestor(gestor);
        ArrayList<Token> tokens = analizador.analizar(texto);

        actualizarTablaSimbolos(tokens);
        vista.colorearCodigo(tokens);
        marcarErroresEnVista(gestor);
    }

    private void compilacionCompleta() {
        String texto = vista.getAreaEscritura().getText();

        GestorErrores gestor = new GestorErrores();
        analizador.setGestor(gestor);
        ArrayList<Token> tokens = analizador.analizar(texto);

        actualizarTablaSimbolos(tokens);
        vista.colorearCodigo(tokens);
        vista.getModeloTablaComprobacion().setRowCount(0);

        vista.printConsola("Ejecutando...");

        if (!gestor.hayErrores()) {
            AnalizadorSemantico semantico = new AnalizadorSemantico();
            semantico.setGestor(gestor);

            AnalizadorSintactico sintactico = new AnalizadorSintactico(tokens, semantico);
            sintactico.setGestor(gestor);
            sintactico.analizar();

            llenarTablaComprobacion(sintactico);

            
            for (String msg : sintactico.getMensajes()) {
                vista.printConsola(msg);
            }
            
        }

        if (gestor.hayErrores()) {
            /* 
            for (String linea : gestor.formatear()) {
                vista.printConsola(linea);
            }
            */
            vista.printConsola(gestor.resumen());
        } else {
            vista.printConsola("Compilación exitosa :)");
        }

        vista.printConsola("Da clic en 'Ver Tabla de Comprobación' para ver los pasos del análisis sintáctico.");

        marcarErroresEnVista(gestor);
    }

    private void actualizarTablaSimbolos(ArrayList<Token> tokens) {
        vista.getModeloTabla().setRowCount(0);
        for (Token t : tokens) {
            vista.getModeloTabla().addRow(new Object[]{t.tipo, t.valor});
        }
    }

    private void marcarErroresEnVista(GestorErrores gestor) {
        List<int[]> posiciones = new ArrayList<>();
        List<String> mensajes  = new ArrayList<>();
        for (ErrorCompilacion e : gestor.getErrores()) {
            int longitud = (e.lexema != null && !e.lexema.isEmpty()) ? e.lexema.length() : 1;
            posiciones.add(new int[]{e.linea, e.columna, longitud});
            mensajes.add(construirTooltip(e));
        }
        vista.marcarErrores(posiciones, mensajes);
    }

    private String construirTooltip(ErrorCompilacion e) {
        StringBuilder sb = new StringBuilder("<html>");
        sb.append("<b>[").append(e.fase.getEtiqueta()).append(" ").append(e.codigo).append("]</b><br>");
        sb.append(e.mensaje);
        if (e.sugerencia != null && !e.sugerencia.isEmpty()) {
            sb.append("<br><i>").append(e.sugerencia).append("</i>");
        }
        sb.append("</html>");
        return sb.toString();
    }

    private void llenarTablaComprobacion(AnalizadorSintactico sintactico) {
        for (PasoComprobacion paso : sintactico.getPasos()) {
            vista.getModeloTablaComprobacion().addRow(new Object[]{paso.pila, paso.entrada, paso.accion});
        }
    }

    private void cambiarTamanoFuente(int cambio) {
        tamanioFuenteActual = Math.max(8, Math.min(48, tamanioFuenteActual + cambio));

        Font fuenteCodigo = new Font("Consolas", Font.PLAIN, tamanioFuenteActual);
        vista.getAreaEscritura().setFont(fuenteCodigo);
        vista.getAreaNumeros().setFont(fuenteCodigo);
        vista.getConsola().setFont(fuenteCodigo);

        vista.getAreaEscritura().revalidate();
        vista.getAreaNumeros().revalidate();
        vista.getAreaEscritura().repaint();
        vista.getAreaNumeros().repaint();
    }
}
