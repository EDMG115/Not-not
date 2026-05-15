
/**
 *
 * @author edwin
 */


import javax.swing.SwingUtilities;

import codigo.Controlador;
import codigo.analizadorLexico.AnalizadorLexico;
import vista.Ventana;

public class Principal {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            Ventana vista = new Ventana();
            AnalizadorLexico modelo = new AnalizadorLexico();
            
            // El controlador enlaza ambos
            Controlador controlador = new Controlador(vista, modelo);
        });
    }
}
