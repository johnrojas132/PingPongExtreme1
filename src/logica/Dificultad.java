/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package logica;

/**
 *
 * @author efer0
 */
public enum Dificultad {
    
    // Niveles de dificultad del juego
    FACIL(3, 0.10, 2500, 3),
    NORMAL(5, 0.20, 1800, 5),
    DIFICIL(7, 0.30, 1200, 8),
    EXTREMO(9, 0.55, 700, 12);

    // Velocidad inicial de las bolas
    private final int velocidadBase;
    // Probabilidad de generar una bola especial
    private final double probabilidadEspecial;
    // Tiempo entre la generación de bolas
    private final int intervaloGeneracionMs;
    // Cantidad máxima de bolas permitidas
    private final int maxBolas;

    // Constructor de la dificultad
    Dificultad(int velocidadBase, double probabilidadEspecial, int intervaloGeneracionMs, int maxBolas) {
        this.velocidadBase = velocidadBase;
        this.probabilidadEspecial = probabilidadEspecial;
        this.intervaloGeneracionMs = intervaloGeneracionMs;
        this.maxBolas = maxBolas;
    }

    // Devuelve la velocidad base
    public int getVelocidadBase() {
        return velocidadBase;
    }

    // Devuelve la probabilidad de una bola especial
    public double getProbabilidadEspecial() {
        return probabilidadEspecial;
    }

    // Devuelve el tiempo entre generaciones
    public int getIntervaloGeneracionMs() {
        return intervaloGeneracionMs;
    }

    // Devuelve el máximo de bolas
    public int getMaxBolas() {
        return maxBolas;
    }
}

