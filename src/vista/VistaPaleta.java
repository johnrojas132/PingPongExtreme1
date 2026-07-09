/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;
import modelo.Paleta;
import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Color;

/**
 *
 * @author Chess
 */
public class VistaPaleta extends JPanel {
     private Paleta paleta;

    public VistaPaleta(Paleta paleta) {
        this.paleta = paleta;

        // Posición inicial
        setBounds(paleta.getX(), paleta.getY(),
                  paleta.getAncho(), paleta.getAlto());
    }

    public void actualizarPosicion() {
        setBounds(paleta.getX(), paleta.getY(),
                  paleta.getAncho(), paleta.getAlto());
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());
    }
    

    
}
