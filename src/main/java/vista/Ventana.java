package vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.text.Element;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

import codigo.analizadorLexico.AnalizadorLexico;

import java.util.List;

public class Ventana extends JFrame {

    private JTextPane areaEscritura;
    private JTextPane areaNumeros;

    private JTable tablaResultados;
    private DefaultTableModel modeloTabla;

    private JTable tablaComprobacion;
    private DefaultTableModel modeloTablaComprobacion;

    private JButton btnVerTablaComprobacion;
    private JButton btnVolverComprobacion;

    private JTextArea consola;

    private JButton btnEjecutar, btnEjemplo, btnCopiar, btnVerTabla, btnVolverEditor, btnAumentarFuente, btnDisminuirFuente;
    private JPanel panelCards;
    private CardLayout cardLayout;

    private final Color COLOR_FONDO = new Color(250, 252, 255);
    private final Color COLOR_PANEL = new Color(240, 244, 248);
    private final Color COLOR_TEXTO = new Color(40, 44, 52);

    private final Color COLOR_BOTON = new Color(225, 232, 240);
    private final Color COLOR_BOTON_HOVER = new Color(210, 220, 235);

    private final Color COLOR_ACCENTO = new Color(79, 139, 245);
    private final Color COLOR_BORDE = new Color(220, 225, 230);
    private final Color COLOR_LINEAS = new Color(130, 140, 150);

    // Editor
    private final Color COLOR_EDITOR_FONDO = new Color(255, 255, 255);
    private final Color COLOR_CODIGO_BASE = new Color(60, 60, 60);

    private final Font fuenteNormal = new Font("Segoe UI", Font.PLAIN, 14);

    private int tamanioFuenteActual = 16;
    private Font fuenteCodigo = new Font("Consolas", Font.PLAIN, tamanioFuenteActual);

    private int xMouse, yMouse;
    private int lineasActuales = 0;

    private final List<int[]> regionesError = new ArrayList<>();
    private final List<String> mensajesError = new ArrayList<>();

    public Ventana() {
        super("Analizador Lexico");

        UIManager.put("ToolTip.background", COLOR_ACCENTO);
        UIManager.put("ToolTip.foreground", Color.WHITE);

        ToolTipManager.sharedInstance().setDismissDelay(Integer.MAX_VALUE);

        setUndecorated(true);
        crearVista();
        setVisible(true);
    }

    private void crearVista() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO);
        getRootPane().setBorder(new LineBorder(COLOR_BORDE, 1));

        crearBarraTitulo();

        cardLayout = new CardLayout();
        panelCards = new JPanel(cardLayout);
        panelCards.setBackground(COLOR_FONDO);
        panelCards.setBorder(new EmptyBorder(15, 15, 15, 15));

        crearVistaEditor();
        crearVistaTabla();
        crearVistaComprobacion();
        crearConsolaInferior();

        add(panelCards, BorderLayout.CENTER);
    }

    private void crearVistaEditor() {
        JPanel panelEditor = new JPanel(new BorderLayout(0, 10));
        panelEditor.setBackground(COLOR_FONDO);

        JLabel lblTitulo = new JLabel("Editor de Código Fuente");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(COLOR_TEXTO);

        areaEscritura = new JTextPane();
        areaEscritura.setFont(fuenteCodigo);
        areaEscritura.setBackground(COLOR_FONDO);
        areaEscritura.setForeground(COLOR_CODIGO_BASE);
        areaEscritura.setCaretColor(COLOR_ACCENTO);
        areaEscritura.setMargin(new Insets(10, 10, 10, 10));

        areaNumeros = new JTextPane();
        areaNumeros.setEditable(false);
        areaNumeros.setBackground(COLOR_PANEL);
        areaNumeros.setForeground(COLOR_LINEAS);
        areaNumeros.setFont(fuenteCodigo);
        areaNumeros.setMargin(new Insets(10, 4, 10, 5));

        StyledDocument doc = areaNumeros.getStyledDocument();
        SimpleAttributeSet right = new SimpleAttributeSet();
        StyleConstants.setAlignment(right, StyleConstants.ALIGN_RIGHT);
        doc.setParagraphAttributes(0, doc.getLength(), right, false);

        JScrollPane scrollEscritura = new JScrollPane(areaEscritura);
        scrollEscritura.setRowHeaderView(areaNumeros);
        estilizarScrollPane(scrollEscritura);

        areaEscritura.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                actualizarLineas();
            }

            public void removeUpdate(DocumentEvent e) {
                actualizarLineas();
            }

            public void changedUpdate(DocumentEvent e) {
                actualizarLineas();
            }
        });

        areaEscritura.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                @SuppressWarnings("deprecation")
                int pos = areaEscritura.viewToModel(e.getPoint());
                String tooltip = null;
                for (int i = 0; i < regionesError.size(); i++) {
                    int[] rango = regionesError.get(i);
                    if (pos >= rango[0] && pos < rango[1]) {
                        tooltip = mensajesError.get(i);
                        break;
                    }
                }
                areaEscritura.setToolTipText(tooltip);
            }
        });

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelBotones.setBackground(COLOR_FONDO);

        btnDisminuirFuente = crearBotonControl("-");
        btnAumentarFuente = crearBotonControl("+");

        btnEjemplo = crearBoton("Cargar Ejemplo", COLOR_BOTON, COLOR_TEXTO);
        btnCopiar = crearBoton("Copiar", COLOR_BOTON, COLOR_TEXTO);

        btnVerTabla = crearBoton("Ver Tabla de Símbolos", COLOR_PANEL, COLOR_TEXTO);
        btnVerTablaComprobacion = crearBoton("Ver Tabla de Comprobación", COLOR_PANEL, COLOR_TEXTO);
        btnEjecutar = crearBoton("Analizar Código", COLOR_ACCENTO, Color.WHITE);

        panelBotones.add(btnDisminuirFuente);
        panelBotones.add(btnAumentarFuente);
        panelBotones.add(Box.createHorizontalStrut(10)); // Un pequeño separador
        panelBotones.add(btnEjemplo);
        panelBotones.add(btnCopiar);
        panelBotones.add(btnEjecutar);
        panelBotones.add(Box.createHorizontalStrut(20));
        panelBotones.add(btnVerTabla);
        panelBotones.add(btnVerTablaComprobacion);

        panelEditor.add(lblTitulo, BorderLayout.NORTH);
        panelEditor.add(scrollEscritura, BorderLayout.CENTER);
        panelEditor.add(panelBotones, BorderLayout.SOUTH);

        panelCards.add(panelEditor, "EDITOR");
    }

    private void crearVistaTabla() {

        JPanel panelTabla = new JPanel(new BorderLayout(0, 10));
        panelTabla.setBackground(COLOR_FONDO);

        JLabel lblTitulo = new JLabel("Tabla de Símbolos y Tokens");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(COLOR_TEXTO);

        modeloTabla = new DefaultTableModel(new Object[] { "TIPO", "VALOR / CARACTER" }, 0);
        tablaResultados = new JTable(modeloTabla);
        estilizarTabla(tablaResultados);

        JScrollPane scrollTabla = new JScrollPane(tablaResultados);
        estilizarScrollPane(scrollTabla);
        scrollTabla.getViewport().setBackground(COLOR_FONDO);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelBotones.setBackground(COLOR_FONDO);

        btnVolverEditor = crearBoton("← Volver al Editor", COLOR_BOTON, COLOR_TEXTO);

        panelBotones.add(btnVolverEditor);

        panelTabla.add(lblTitulo, BorderLayout.NORTH);
        panelTabla.add(scrollTabla, BorderLayout.CENTER);
        panelTabla.add(panelBotones, BorderLayout.SOUTH);

        panelCards.add(panelTabla, "TABLA");
    }

    private void crearVistaComprobacion() {

        JPanel panelComprobacion = new JPanel(new BorderLayout(0, 10));

        panelComprobacion.setBackground(COLOR_FONDO);

        JLabel lblTitulo = new JLabel("Tabla de Comprobación");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(COLOR_TEXTO);
        modeloTablaComprobacion = new DefaultTableModel(new Object[] { "Pila", "Entrada", "Reducción" }, 0);
        tablaComprobacion = new JTable(modeloTablaComprobacion);

        TableColumnModel columnModel = tablaComprobacion.getColumnModel();

        TableColumn columna1 = columnModel.getColumn(1);

        DefaultTableCellRenderer renderRight = new DefaultTableCellRenderer();
        renderRight.setHorizontalAlignment(SwingConstants.RIGHT);

        columna1.setCellRenderer(renderRight);

        TableColumn columna2 = columnModel.getColumn(2);

        DefaultTableCellRenderer renderCenter = new DefaultTableCellRenderer();
        renderCenter.setHorizontalAlignment(SwingConstants.CENTER);

        columna2.setCellRenderer(renderCenter);

        estilizarTabla(tablaComprobacion);
        JScrollPane scrollComprobacion = new JScrollPane(tablaComprobacion);

        estilizarScrollPane(scrollComprobacion);
        scrollComprobacion.getViewport().setBackground(COLOR_FONDO);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

        panelBotones.setBackground(COLOR_FONDO);
        btnVolverComprobacion = crearBoton("← Volver al Editor", COLOR_BOTON, COLOR_TEXTO);
        panelBotones.add(btnVolverComprobacion);

        panelComprobacion.add(lblTitulo, BorderLayout.NORTH);
        panelComprobacion.add(scrollComprobacion, BorderLayout.CENTER);
        panelComprobacion.add(panelBotones, BorderLayout.SOUTH);
        panelCards.add(panelComprobacion, "COMPROBACION");
    }

    private void crearConsolaInferior() {
        JPanel panelConsola = new JPanel(new BorderLayout());
        panelConsola.setBackground(COLOR_PANEL);
        panelConsola.setPreferredSize(new Dimension(getWidth(), 160));
        panelConsola.setBorder(new LineBorder(COLOR_BORDE, 1, false));

        JLabel lblConsola = new JLabel("  Terminal / Consola");
        lblConsola.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblConsola.setForeground(COLOR_TEXTO);
        lblConsola.setBorder(new EmptyBorder(5, 5, 5, 5));

        consola = new JTextArea();
        consola.setEditable(false);
        consola.setFont(fuenteCodigo);
        consola.setBackground(COLOR_PANEL);
        consola.setForeground(COLOR_TEXTO);
        consola.setMargin(new Insets(5, 10, 10, 10));

        JScrollPane scrollConsola = new JScrollPane(consola);
        scrollConsola.setBorder(null);
        estilizarScrollPane(scrollConsola);

        panelConsola.add(lblConsola, BorderLayout.NORTH);
        panelConsola.add(scrollConsola, BorderLayout.CENTER);

        add(panelConsola, BorderLayout.SOUTH);
    }

    private void actualizarLineas() {
        int lineas;

        String text = areaEscritura.getText();

        if (text == null || text.isEmpty()) {
            lineas = 0;
        }

        lineas = text.split("\r\n|\r|\n", -1).length;

        if (lineas == lineasActuales) {
            return;
        }
        lineasActuales = lineas;

        StringBuilder textoNumeros = new StringBuilder();
        for (int i = 1; i <= lineas; i++) {
            textoNumeros.append(i).append("\n");
        }

        areaNumeros.setText(textoNumeros.toString());

        StyledDocument doc = areaNumeros.getStyledDocument();
        SimpleAttributeSet right = new SimpleAttributeSet();
        StyleConstants.setAlignment(right, StyleConstants.ALIGN_RIGHT);
        doc.setParagraphAttributes(0, doc.getLength(), right, false);
    }

    private void crearBarraTitulo() {
        JPanel barraTitulo = new JPanel(new BorderLayout());
        barraTitulo.setBackground(COLOR_FONDO);
        barraTitulo.setPreferredSize(new Dimension(getWidth(), 35));
        barraTitulo.setBorder(new LineBorder(COLOR_BORDE, 1, false));

        JLabel titulo = new JLabel("  Analizador Sintáctico y Léxico");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titulo.setForeground(COLOR_TEXTO);
        barraTitulo.add(titulo, BorderLayout.WEST);

        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelControles.setBackground(COLOR_FONDO);

        JButton btnMinimizar = crearBotonControl("-");
        JButton btnCerrar = crearBotonControl("X");

        btnCerrar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnCerrar.setBackground(Color.RED);
                btnCerrar.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnCerrar.setBackground(COLOR_FONDO);
                btnCerrar.setForeground(COLOR_TEXTO);
            }
        });

        btnCerrar.addActionListener(e -> System.exit(0));
        btnMinimizar.addActionListener(e -> setState(JFrame.ICONIFIED));

        panelControles.add(btnMinimizar);
        panelControles.add(btnCerrar);
        barraTitulo.add(panelControles, BorderLayout.EAST);

        barraTitulo.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                xMouse = e.getX();
                yMouse = e.getY();
            }
        });
        barraTitulo.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                setLocation(e.getXOnScreen() - xMouse, e.getYOnScreen() - yMouse);
            }
        });

        add(barraTitulo, BorderLayout.NORTH);
    }

    private JButton crearBoton(String texto, Color fondo, Color colorTexto) {
        JButton btn = new JButton(texto);
        btn.setFont(fuenteNormal);
        btn.setBackground(fondo);
        btn.setForeground(colorTexto);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        int width = texto.length() > 15 ? 180 : 130;
        btn.setPreferredSize(new Dimension(width, 35));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (fondo.equals(COLOR_ACCENTO)) {
                    btn.setBackground(new Color(0, 100, 190));
                } else {
                    btn.setBackground(COLOR_BOTON_HOVER);
                }
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(fondo);
            }
        });
        return btn;
    }

    private JButton crearBotonControl(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(COLOR_FONDO);
        btn.setForeground(COLOR_TEXTO);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(45, 35));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (!texto.equals("X")) {
                    btn.setBackground(COLOR_BOTON_HOVER);
                }
            }

            public void mouseExited(MouseEvent e) {
                if (!texto.equals("X")) {
                    btn.setBackground(COLOR_FONDO);
                }
            }
        });
        return btn;
    }

    private void estilizarScrollPane(JScrollPane scroll) {
        scroll.setBorder(new LineBorder(COLOR_BORDE, 1));
        scroll.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = COLOR_BORDE;
                this.trackColor = COLOR_FONDO;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return crearBotonVacio();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return crearBotonVacio();
            }
        });
    }

    private JButton crearBotonVacio() {
        JButton btn = new JButton();
        btn.setPreferredSize(new Dimension(0, 0));
        return btn;
    }

    private void estilizarTabla(JTable tabla) {
        tabla.setFont(fuenteNormal);
        tabla.setRowHeight(30);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(COLOR_BORDE);
        tabla.setSelectionBackground(COLOR_PANEL);
        tabla.setSelectionForeground(COLOR_TEXTO);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(COLOR_FONDO);
        header.setForeground(COLOR_TEXTO);
        header.setBorder(new LineBorder(COLOR_BORDE, 1));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);
    }

    public void colorearCodigo(ArrayList<AnalizadorLexico.Token> tokens) {
        regionesError.clear();
        mensajesError.clear();
        areaEscritura.setToolTipText(null);

        StyledDocument doc = areaEscritura.getStyledDocument();

        SimpleAttributeSet base = new SimpleAttributeSet();
        StyleConstants.setForeground(base, COLOR_CODIGO_BASE);
        doc.setCharacterAttributes(0, doc.getLength(), base, true);

        // Palabras reservadas, booleanos y null -> azul elegante
        SimpleAttributeSet reservado = new SimpleAttributeSet();
        StyleConstants.setForeground(reservado, new Color(0, 86, 179));

        // Números -> morado suave
        SimpleAttributeSet numero = new SimpleAttributeSet();
        StyleConstants.setForeground(numero, new Color(128, 0, 128));

        // Strings -> verde moderno
        SimpleAttributeSet string = new SimpleAttributeSet();
        StyleConstants.setForeground(string, new Color(34, 139, 34));

        // Variables -> negro grisáceo
        SimpleAttributeSet variable = new SimpleAttributeSet();
        StyleConstants.setForeground(variable, new Color(127, 56, 161));

        // Métodos -> naranja suave
        SimpleAttributeSet metodo = new SimpleAttributeSet();
        StyleConstants.setForeground(metodo, new Color(196, 90, 0));

        // Delimitadores -> gris elegante
        SimpleAttributeSet delimitador = new SimpleAttributeSet();
        StyleConstants.setForeground(delimitador, new Color(120, 120, 120));

        // Operadores y asignación -> verde azulado
        SimpleAttributeSet operador = new SimpleAttributeSet();
        StyleConstants.setForeground(operador, new Color(0, 120, 120));

        SimpleAttributeSet booleano = new SimpleAttributeSet();
        StyleConstants.setForeground(booleano, new Color(255, 90, 32));

        // Error -> rojo visible pero no chillante
        SimpleAttributeSet error = new SimpleAttributeSet();
        StyleConstants.setUnderline(error, true);
        StyleConstants.setForeground(error, new Color(200, 40, 40));

        for (AnalizadorLexico.Token token : tokens) {
            SimpleAttributeSet estilo = null;

            switch (token.tipo) {
                case "BOOLEANO":
                    estilo = booleano;
                    break;
                case "PALABRA_RESERVADA":
                case "null":
                    estilo = reservado;
                    break;
                case "NUMERO":
                    estilo = numero;
                    break;
                case "STRING":
                    estilo = string;
                    break;
                case "VARIABLE":
                    estilo = variable;
                    break;
                case "METODO":
                    estilo = metodo;
                    break;
                case "DELIMITADOR":
                    estilo = delimitador;
                    break;
                case "OPERADOR":
                case "ASIGNACION":
                    estilo = operador;
                    break;
                case "ERROR":
                    estilo = error;
                    break;
            }

            if (estilo != null && token.inicio >= 0 && token.inicio + token.longitud <= doc.getLength()) {
                doc.setCharacterAttributes(token.inicio, token.longitud, estilo, false);
            }
        }
    }

    public JTextPane getAreaEscritura() {
        return areaEscritura;
    }

    public DefaultTableModel getModeloTabla() {
        return modeloTabla;
    }

    public JTextArea getConsola() {
        return consola;
    }

    public JButton getBtnEjecutar() {
        return btnEjecutar;
    }

    public JButton getBtnEjemplo() {
        return btnEjemplo;
    }

    public JButton getBtnCopiar() {
        return btnCopiar;
    }

    public JButton getBtnVerTabla() {
        return btnVerTabla;
    }

    public JButton getBtnVolverEditor() {
        return btnVolverEditor;
    }

    public JPanel getPanelCards() {
        return panelCards;
    }

    public CardLayout getCardLayout() {
        return cardLayout;
    }

    public JButton getBtnAumentarFuente() {
        return btnAumentarFuente;
    }

    public JButton getBtnDisminuirFuente() {
        return btnDisminuirFuente;
    }

    public JTextPane getAreaNumeros() {
        return areaNumeros;
    }

    public void printConsola(String texto) {
        consola.append("> " + texto + "\n");
    }

    public JTable getTablaComprobacion() {
        return tablaComprobacion;
    }

    public DefaultTableModel getModeloTablaComprobacion() {
        return modeloTablaComprobacion;
    }

    public JButton getBtnVerTablaComprobacion() {
        return btnVerTablaComprobacion;
    }

    public JButton getBtnVolverComprobacion() {
        return btnVolverComprobacion;
    }

    public void marcarErrores(List<int[]> posiciones, List<String> mensajes) {
        regionesError.clear();
        mensajesError.clear();

        StyledDocument doc = areaEscritura.getStyledDocument();

        SimpleAttributeSet errorStyle = new SimpleAttributeSet();
        StyleConstants.setUnderline(errorStyle, true);
        StyleConstants.setForeground(errorStyle, new Color(200, 40, 40));
        StyleConstants.setBackground(errorStyle, new Color(255, 235, 235));

        for (int i = 0; i < posiciones.size(); i++) {
            int[] pos = posiciones.get(i);
            int lineaIdx = pos[0] - 1;
            int col = Math.max(0, pos[1] - 1);
            int longitud = pos[2];

            Element root = doc.getDefaultRootElement();
            if (lineaIdx < 0 || lineaIdx >= root.getElementCount())
                continue;

            Element lineElem = root.getElement(lineaIdx);
            int lineStart = lineElem.getStartOffset();
            int lineEnd = lineElem.getEndOffset() - 1;

            int start = Math.min(lineStart + col, lineEnd);
            int len = Math.min(longitud, doc.getLength() - start);
            if (len <= 0)
                continue;

            doc.setCharacterAttributes(start, len, errorStyle, false);
            regionesError.add(new int[] { start, start + len });
            mensajesError.add(mensajes.get(i));
        }
    }
}