/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package control;
import modelo.Paleta;
import modelo.Jugador;
import vista.VentanaPrincipal;
import util.Constante;
import vista.VistaPaleta;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JOptionPane;

/**
 *
 * @author Chess
 */
public class ControladorPartida {
     // Interfaz para comunicar eventos a la vista 
    public interface OyentePartida {
        void onTemporizadorActualizado(int segundosRestantes);
        void onFinDeRonda(int numeroRonda, String resultadoRonda);
        void onFinDePartida(String nombreGanador, Jugador izquierdo, Jugador derecho);
    }

    // Configuración del juego
    private static final int TIEMPO_INICIAL_RONDA = 60; // duración de cada ronda en segundos
    private static final int TOTAL_RONDAS = 3; // máximo de rondas
    private static final int RONDAS_PARA_GANAR = 2; // rondas necesarias para ganar

    // Jugadores
    private final Jugador jugadorIzquierdo;
    private final Jugador jugadorDerecho;

    // Oyente para actualizar la interfaz
    private final OyentePartida oyente;

    // Timer para controlar el tiempo de cada ronda
    private Timer temporizadorRonda;

    // Variables de estado
    private int segundosRestantes;
    private int rondaActual;
    private int puntosInicioRondaIzquierdo;
    private int puntosInicioRondaDerecho;
    private boolean partidaEnCurso;
    private volatile boolean pausado;
    private ControladorPaletas controladorPaletas;

    // Constructor
    public ControladorPartida(Jugador jugadorIzquierdo, Jugador jugadorDerecho, OyentePartida oyente) {
        this.jugadorIzquierdo = jugadorIzquierdo;
        this.jugadorDerecho = jugadorDerecho;
        this.oyente = oyente;
    }
    public void establecerControladorPaletas(ControladorPaletas controladorPaletas) {
    this.controladorPaletas = controladorPaletas;
    
    }

    // Inicia la partida
    public synchronized void iniciarPartida() {
        if (partidaEnCurso) {
            return; // evita iniciar otra vez si ya está corriendo
        }

        // Reinicia rondas ganadas
        jugadorIzquierdo.reiniciarRondas();
        jugadorDerecho.reiniciarRondas();

        rondaActual = 0;
        partidaEnCurso = true;
        pausado = false;

        iniciarSiguienteRonda();
    }

    // Empieza una nueva ronda
    private void iniciarSiguienteRonda() {
        rondaActual++;
        segundosRestantes = TIEMPO_INICIAL_RONDA;

        // Guarda los puntos actuales para calcular los de la ronda
        puntosInicioRondaIzquierdo = jugadorIzquierdo.obtenerPuntos();
        puntosInicioRondaDerecho = jugadorDerecho.obtenerPuntos();

        // Detiene el timer anterior si existe
        if (temporizadorRonda != null) {
            temporizadorRonda.stop();
        }

        // Crea un nuevo timer que se ejecuta cada segundo
        temporizadorRonda = new Timer(1000, e -> tick());
        temporizadorRonda.start();

        // Notifica a la vista
        oyente.onTemporizadorActualizado(segundosRestantes);
    }

    // Se ejecuta cada segundo
    private void tick() {
        if (pausado) {
            return; // si está en pausa no hace nada
        }

        segundosRestantes--;
        oyente.onTemporizadorActualizado(segundosRestantes);

        // Si se acaba el tiempo, termina la ronda
        if (segundosRestantes <= 0) {
            temporizadorRonda.stop();
            finalizarRonda();
        }
    }

    // Calcula el resultado de la ronda
    private void finalizarRonda() {
        // Calcula puntos obtenidos en esta ronda
        int puntosRondaIzquierdo = jugadorIzquierdo.obtenerPuntos() - puntosInicioRondaIzquierdo;
        int puntosRondaDerecho = jugadorDerecho.obtenerPuntos() - puntosInicioRondaDerecho;

        String resultado;

        // Determina quién ganó la ronda
        if (puntosRondaIzquierdo > puntosRondaDerecho) {
            jugadorIzquierdo.sumarRondaGanada();
            resultado = jugadorIzquierdo.getNombre() + " gana la ronda " + rondaActual;
        } else if (puntosRondaDerecho > puntosRondaIzquierdo) {
            jugadorDerecho.sumarRondaGanada();
            resultado = jugadorDerecho.getNombre() + " gana la ronda " + rondaActual;
        } else {
            resultado = "Ronda " + rondaActual + " empatada";
        }

        // Notifica el resultado
        oyente.onFinDeRonda(rondaActual, resultado);

        // Verifica si alguien ya ganó la partida
        boolean alguienGanoLaPartida =
                jugadorIzquierdo.obtenerRondasGanadas() >= RONDAS_PARA_GANAR
                || jugadorDerecho.obtenerRondasGanadas() >= RONDAS_PARA_GANAR;

        // Si ya terminó o se acabaron las rondas
        if (alguienGanoLaPartida || rondaActual >= TOTAL_RONDAS) {
            finalizarPartida();
        } else {
            iniciarSiguienteRonda();
        }
    }

    // Finaliza la partida
    private void finalizarPartida() {
        partidaEnCurso = false;

        String ganador;

        // Determina el ganador final
        if (jugadorIzquierdo.obtenerRondasGanadas() > jugadorDerecho.obtenerRondasGanadas()) {
            ganador = jugadorIzquierdo.getNombre();
        } else if (jugadorDerecho.obtenerRondasGanadas() > jugadorIzquierdo.obtenerRondasGanadas()) {
            ganador = jugadorDerecho.getNombre();
        } else {
            ganador = "Empate";
        }

        // Notifica a la vista
        oyente.onFinDePartida(ganador, jugadorIzquierdo, jugadorDerecho);
    }

    // Pausar o reanudar la partida
     public void alternarPausa() {
        pausado = !pausado;
        
        if (controladorPaletas != null) {
        if (pausado) {
            controladorPaletas.desactivarTeclado();
        } else {
            controladorPaletas.reactivarTeclado();
        }
    }
        
    }

    // Reinicia toda la partida
    public synchronized void reiniciarPartida() {
        if (temporizadorRonda != null) {
            temporizadorRonda.stop();
        }

        // Reinicia puntos y rondas de ambos jugadores
        jugadorIzquierdo.reiniciarPuntos();
        jugadorDerecho.reiniciarPuntos();
        jugadorIzquierdo.reiniciarRondas();
        jugadorDerecho.reiniciarRondas();

        rondaActual = 0;
        partidaEnCurso = false;
        pausado = false;

        // Actualiza el temporizador en la vista
        oyente.onTemporizadorActualizado(TIEMPO_INICIAL_RONDA);
    }

    // Devuelve si el juego está en pausa
    public boolean estaPausado() {
        return pausado;
    }
}
