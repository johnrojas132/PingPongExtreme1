/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logica;

import java.awt.Color;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import static logica.TipoBola.RAPIDA;
import modelo.Paleta;

/**
 *
 * @author efer0
 */
public class Bola implements Runnable {

    // Contador para asignar un ID único a cada bola
    private static final AtomicInteger CONTADOR_ID = new AtomicInteger(0);
    // Tamaño de la bola
    public static final int DIAMETRO = 16;

    // Identificador, tipo y entorno del juego
    private final int id;
    private final TipoBola tipo;
    private final EntornoJuego entorno;

    // Posición y velocidad de la bola
    private double x;
    private double y;
    private double dx;
    private double dy;

    // Estado de la bola
    private volatile boolean activa = true;
    // Indica si la bola fantasma ya atravesó una paleta
    private volatile boolean fantasmaUsada = false;

    // Tiempo entre movimientos
    private final AtomicLong retardoMs = new AtomicLong(30);

    public Bola(TipoBola tipo, EntornoJuego entorno, int velocidadBase) {
        // Asigna un ID único
        this.id = CONTADOR_ID.incrementAndGet();
        this.tipo = tipo;
        this.entorno = entorno;

        // Coloca la bola en el centro
        this.x = entorno.getAncho() / 2.0;
        this.y = entorno.getAlto() / 2.0;

        // Dirección inicial aleatoria
        double signoX = Math.random() < 0.5 ? -1 : 1;
        double signoY = Math.random() < 0.5 ? -1 : 1;
        this.dx = signoX * velocidadBase;
        this.dy = signoY * velocidadBase * (0.5 + Math.random());

        // Aumenta la velocidad si es una bola rápida
        if (tipo == TipoBola.RAPIDA) {
            this.dx *= 1.6;
            this.dy *= 1.6;
        }

        // Calcula el retardo inicial
        int delayInicial = Math.max(8, 34 - velocidadBase * 2);
        this.retardoMs.set(delayInicial);
    }

    // Devuelve el ID
    public int getId() {
        return id;
    }

    // Devuelve el tipo de bola
    public TipoBola getTipo() {
        return tipo;
    }

    // Devuelve el color de la bola
    public Color getColor() {
        return tipo.getColor();
    }

    // Devuelve la posición X
    public synchronized int getX() {
        return (int) x;
    }

    // Devuelve la posición Y
    public synchronized int getY() {
        return (int) y;
    }

    // Detiene la bola
    public void detener() {
        activa = false;
    }

    @Override
    public void run() {
        try {
            // Ejecuta el movimiento mientras la partida esté activa
            while (activa && entorno.isPartidaActiva()) {

                // Espera si el juego está en pausa
                if (entorno.isPausado()) {
                    Thread.sleep(50);
                    continue;
                }

                moverUnPaso();
                reboteEnBordes();
                boolean choco = verificarColisionPaleta();
                if (!choco && verificarSalidaLateral()) {
                    break;
                }

                Thread.sleep(retardoMs.get());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            // Elimina la bola al finalizar
            entorno.eliminarBola(this);
        }
    }

    // Mueve la bola
    private synchronized void moverUnPaso() {
        x += dx;
        y += dy;
    }

    // Hace rebotar la bola en los bordes superior e inferior
    private synchronized void reboteEnBordes() {
        if (y <= 0) {
            y = 0;
            dy = Math.abs(dy);
        } else if (y >= entorno.getAlto() - DIAMETRO) {
            y = entorno.getAlto() - DIAMETRO;
            dy = -Math.abs(dy);
        }
    }

    
    //Verifica si la bola chocó con alguna paleta.
     
    private boolean verificarColisionPaleta() {
        int bolaX;
        int bolaY;
        synchronized (this) {
            bolaX = (int) x;
            bolaY = (int) y;
        }

        Paleta paletaIzq = entorno.getPaletaIzquierda();
        Paleta paletaDer = entorno.getPaletaDerecha();

        if (dx < 0 && paletaIzq.intersectaCon(bolaX, bolaY, DIAMETRO)) {
            return procesarImpacto(jugadorAfectadoPorEfecto(1));
        }
        if (dx > 0 && paletaDer.intersectaCon(bolaX, bolaY, DIAMETRO)) {
            return procesarImpacto(jugadorAfectadoPorEfecto(2));
        }
        return false;
    }

    // Obtiene el jugador que recibirá el efecto especial
    private int jugadorAfectadoPorEfecto(int jugadorQueGolpeo) {
        return jugadorQueGolpeo == 1 ? 2 : 1;
    }

    // Procesa el impacto de la bola con una paleta
    private synchronized boolean procesarImpacto(int jugadorRival) {

        // La bola fantasma atraviesa una vez la paleta
        if (tipo == TipoBola.FANTASMA && !fantasmaUsada) {
            fantasmaUsada = true;
            return false;
        }

        // Cambia la dirección de la bola
        dx = -dx;

        switch (tipo) {
            case RAPIDA:
                // Aumenta la velocidad
                dx *= 1.15;
                dy *= 1.15;
                break;
            case CONGELANTE:
                // Congela la paleta rival
                entorno.congelarPaleta(jugadorRival, 3000);
                break;
            default:
                break;
        }

        // Reduce ligeramente el retardo
        retardoMs.set(Math.max(6, retardoMs.get() - 1));
        return true;
    }
    
     //Verifica si la bola salió por un lado de la cancha.
     
    private boolean verificarSalidaLateral() {
        double xActual;
        synchronized (this) {
            xActual = x;
        }

        if (xActual < -DIAMETRO) {
            // Punto para el jugador derecho
            entorno.registrarPunto(2, tipo.getPuntos());
            activa = false;
            return true;
        }
        if (xActual > entorno.getAncho() + DIAMETRO) {
            // Punto para el jugador izquierdo
            entorno.registrarPunto(1, tipo.getPuntos());
            activa = false;
            return true;
        }
        return false;
    }
}
