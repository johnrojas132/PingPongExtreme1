/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.awt.Rectangle;

/**
 *
 * @author Chess
 */
public class Paleta {
    // Tamaño de la paleta

    public static final int ANCHO = 15;
    public static final int ALTO = 90;

    private static final int ALTO_AREA_JUEGO = 380;

    // Velocidad a la que se mueve la paleta
    private static final int VELOCIDAD = 8;

    // Posición horizontal fija
    private final int x;

    // Posición vertical 
    private volatile int y;

    private volatile boolean congelada = false;

private static final java.util.concurrent.ScheduledExecutorService PROGRAMADOR_DESCONGELADO =
        java.util.concurrent.Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "descongelar-paleta");
            t.setDaemon(true);
            return t;
        });
    
    
 
    // Constructor, recibe la posición en X
    public Paleta(int x) {
        this.x = x;
        // Se coloca al centro al iniciar
        this.y = (ALTO_AREA_JUEGO - ALTO) / 2;
    }

    
    
    // Mueve la paleta hacia arriba
    public synchronized void moverArriba() {
        
        if (congelada) {
        return;
    }
        y -= VELOCIDAD;

        // Evita que salga por la parte superior
        if (y < 0) {
            y = 0;
        }
    }

    // Mueve la paleta hacia abajo el if congelado en el comando de la bola especial del integrante 3
    public synchronized void moverAbajo() {
        
        if (congelada) {
        return;
    }
        y += VELOCIDAD;

        // Evita que salga por la parte inferior
        int limite = ALTO_AREA_JUEGO - ALTO;
        if (y > limite) {
            y = limite;
        }
    }
    //este es un soporte para la bola congelada 
    public void congelar(long milisegundos) {
    congelada = true;
    PROGRAMADOR_DESCONGELADO.schedule(() -> congelada = false,
            milisegundos, java.util.concurrent.TimeUnit.MILLISECONDS);
}

public boolean isCongelada() {
    return congelada;
}

    // Regresa la paleta al centro
    public void reiniciarPosicion() {
        y = (ALTO_AREA_JUEGO - ALTO) / 2;
    }

    // Getters de posición y tamaño
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getAncho() {
        return ANCHO;
    }

    public int getAlto() {
        return ALTO;
    }

    // Verifica si la bola toca la paleta
    public boolean intersectaCon(int bolaX, int bolaY, int diametroBola) {
        boolean solapaH = bolaX < (x + ANCHO) && (bolaX + diametroBola) > x;
        boolean solapaV = bolaY < (y + ALTO) && (bolaY + diametroBola) > y;
        return solapaH && solapaV;
    }
    
}
