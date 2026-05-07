
package codigo;

/**
 *
 * @author edwin
 */


import javax.swing.SwingUtilities;

public class Principal {
    public static void main(String[] args) {
        // Ejecutamos Swing en su propio hilo (Buenas prácticas)
        SwingUtilities.invokeLater(() -> {
            Ventana vista = new Ventana();
            AnalizadorLexico modelo = new AnalizadorLexico();
            
            // El controlador enlaza ambos
            Controlador controlador = new Controlador(vista, modelo);
        });
    }
}
