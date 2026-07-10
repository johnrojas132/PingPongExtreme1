package pingpong;

import vista.VentanaPrincipal;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import control.ControladorPaletas;

/**
 *
 * @author Chess
 */
public class Main {

    public static void main(String[] args) {

        //Se ejecuta en el hilo de eventos 
        SwingUtilities.invokeLater(() -> {

            //nombre del jugador izquierdo controla con W/S
            String nombreIzquierdo = solicitarNombreJugador(
                    "Nombre del jugador izquierdo (W / S):", "Jugador Izquierdo");

            // nombre del jugador derecho controla con las flechas
            String nombreDerecho = solicitarNombreJugador(
                    "Nombre del jugador derecho (\u2191 / \u2193):", "Jugador Derecho");

            //Se crea la ventana principal 
            VentanaPrincipal ventana = new VentanaPrincipal();

            //se asignan los nombres capturados antes de mostrar la ventana
            ventana.setVisible(true);

            // Crea el controlador de las paletas 
            ControladorPaletas controladorPaletas
                    = new ControladorPaletas(
                            ventana,
                            nombreIzquierdo,
                            nombreDerecho
                    );

            // Le pasa el controlador de partida a la ventana
            ventana.establecerControladorPartida(controladorPaletas.getControladorPartida());
            ventana.establecerControladorPaletas(controladorPaletas);
             control.ControladorBolas controladorBolas
                    = new control.ControladorBolas(ventana, controladorPaletas);
            ventana.establecerControladorBolas(controladorBolas);
        });
    }

    //solicita el nombre de un jugador
    private static String solicitarNombreJugador(String mensaje, String nombrePorDefecto) {

        
        String nombre = JOptionPane.showInputDialog(
                null,
                mensaje,
                "Ping Pong Multihilo Extreme",
                JOptionPane.QUESTION_MESSAGE);

        // Si el usuario cancela o deja vacío, usa un nombre por defecto
        if (nombre == null || nombre.trim().isEmpty()) {
            nombre = nombrePorDefecto;
        }

        // Retorna el nombre sin espacios al inicio o final
        return nombre.trim();
    }

}
 