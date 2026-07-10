/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logica;

import java.util.concurrent.ThreadLocalRandom;
/**
 *
 * @author efer0
 */
public class GeneradorBolas implements Runnable {

   // Referencia al entorno del juego
    private final EntornoJuego entorno;
    // Dificultad actual
    private volatile Dificultad dificultad;
    // Indica si el generador sigue funcionando
    private volatile boolean ejecutando = true;

    public GeneradorBolas(EntornoJuego entorno, Dificultad dificultad) {
        this.entorno = entorno;
        this.dificultad = dificultad;
    }

    // Cambia la dificultad del juego
    public void cambiarDificultad(Dificultad nueva) {
        this.dificultad = nueva;
    }

    // Detiene el generador de bolas
    public void detener() {
        ejecutando = false;
    }

    @Override
    public void run() {
        try {
            // Crea la primera bola al iniciar la partida
            crearBolaSiHayCupo();

            while (ejecutando && entorno.isPartidaActiva()) {
                // Espera el tiempo definido por la dificultad
                Thread.sleep(dificultad.getIntervaloGeneracionMs());

                // Si el juego está en pausa, espera
                if (entorno.isPausado()) {
                    continue;
                }

                // Crea una nueva bola si aún hay espacio
                crearBolaSiHayCupo();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Crea una bola si no se alcanzó el límite permitido
    private void crearBolaSiHayCupo() {
        if (entorno.cantidadBolasActivas() >= dificultad.getMaxBolas()) {
            return;
        }

        // Selecciona un tipo de bola aleatorio
        TipoBola tipo = TipoBola.aleatorio(ThreadLocalRandom.current(), dificultad.getProbabilidadEspecial());

        // Crea la nueva bola
        Bola nueva = new Bola(tipo, entorno, dificultad.getVelocidadBase());
        entorno.agregarBola(nueva);

        // Inicia el hilo de la nueva bola
        Thread hiloBola = new Thread(nueva, "bola-" + nueva.getId());
        hiloBola.setDaemon(true);
        hiloBola.start();
    }
}