/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

import logica.Bola;
import javax.swing.JPanel;
import java.awt.Graphics;

/**
 *
 * @author efer0
 */
public class VistaBola extends JPanel {

    // Bola que se mostrará en pantalla
    private final Bola bola;

    public VistaBola(Bola bola) {
        this.bola = bola;
        // Hace transparente el fondo del componente
        setOpaque(false);
        // Coloca la bola en su posición inicial
        actualizarPosicion();
    }

    // Actualiza la posición de la bola en la pantalla
    public void actualizarPosicion() {
        setBounds(bola.getX(), bola.getY(), Bola.DIAMETRO, Bola.DIAMETRO);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Dibuja la bola con su color correspondiente
        g.setColor(bola.getColor());
        g.fillOval(0, 0, getWidth(), getHeight());
    }
}
