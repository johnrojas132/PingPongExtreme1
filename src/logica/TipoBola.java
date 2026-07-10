/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logica;

import java.awt.Color;


/**
 *
 * @author efer0
 */
public enum TipoBola {

    
    
 // Tipos de bolas disponibles en el juego
    NORMAL(Color.WHITE, 1, "Bola normal: suma 1 punto"),
    NEGATIVA(Color.RED, -2, "Bola negativa: resta 2 puntos"),
    BONUS(new Color(60, 120, 255), 2, "Bola bonus: suma 2 puntos"),
    RAPIDA(Color.YELLOW, 1, "Bola rapida: aumenta su propia velocidad al golpear la paleta"),
    FANTASMA(new Color(160, 32, 240), 1, "Bola fantasma: atraviesa una paleta una sola vez"),
    CONGELANTE(new Color(0, 200, 255), 1, "Bola congelante: reduce la velocidad de la paleta rival 3s");

    // Color de la bola
    private final Color color;
    // Puntos que otorga o resta
    private final int puntos;
    // Descripción del efecto
    private final String descripcion;

    // Constructor del tipo de bola
    TipoBola(Color color, int puntos, String descripcion) {
        this.color = color;
        this.puntos = puntos;
        this.descripcion = descripcion;
    }

    // Devuelve el color de la bola
    public Color getColor() {
        return color;
    }

    // Devuelve los puntos de la bola
    public int getPuntos() {
        return puntos;
    }

    // Devuelve la descripción de la bola
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Genera un tipo de bola aleatorio según la probabilidad.
     */
    public static TipoBola aleatorio(java.util.Random rnd, double probabilidadEspecial) {
        // Si no sale una especial, crea una bola normal
        if (rnd.nextDouble() > probabilidadEspecial) {
            return NORMAL;
        }

        // Selecciona una bola especial al azar
        TipoBola[] especiales = {NEGATIVA, BONUS, RAPIDA, FANTASMA, CONGELANTE};
        return especiales[rnd.nextInt(especiales.length)];
    }
}