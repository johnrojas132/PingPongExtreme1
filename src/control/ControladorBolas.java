/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package control;

import logica.Bola;
import logica.Dificultad;
import logica.EntornoJuego;
import logica.GeneradorBolas;
import modelo.Jugador;
import modelo.Paleta;
import vista.PanelJuego;
import vista.VentanaPrincipal;
import vista.VistaBola;

import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;


/**
 *
 * @author efer0
 */
public class ControladorBolas implements EntornoJuego {

     // Tamaño del área de juego
    private static final int ANCHO_CANCHA = 900;
    private static final int ALTO_CANCHA = 380;
    // Tiempo entre cada actualización de la pantalla
    private static final int INTERVALO_REPINTADO_MS = 16;

    // Referencias principales de la interfaz
    private final VentanaPrincipal ventana;
    private final PanelJuego panelJuego;

    // Paletas y jugadores
    private final Paleta paletaIzquierda;
    private final Paleta paletaDerecha;
    private final Jugador jugadorIzquierdo;
    private final Jugador jugadorDerecho;
    private final ControladorPartida controladorPartida;

    // Lista de bolas activas
    private final CopyOnWriteArrayList<Bola> bolas = new CopyOnWriteArrayList<>();

    // Relaciona cada bola con su vista gráfica
    private final Map<Bola, VistaBola> vistasPorBola = new ConcurrentHashMap<>();

    // Generador de bolas
    private GeneradorBolas generador;
    private Thread hiloGenerador;

    // Estado de la partida
    private volatile boolean partidaActiva = false;
    private volatile Dificultad dificultad = Dificultad.NORMAL;

    // Temporizador para actualizar la vista
    private final Timer temporizadorRepintado;

    public ControladorBolas(VentanaPrincipal ventana, ControladorPaletas controladorPaletas) {
        this.ventana = ventana;
        this.panelJuego = ventana.getPanelJuego();

        // Obtiene las paletas y jugadores
        this.paletaIzquierda = controladorPaletas.getPaletaIzquierda();
        this.paletaDerecha = controladorPaletas.getPaletaDerecha();
        this.jugadorIzquierdo = controladorPaletas.getJugadorIzquierdo();
        this.jugadorDerecho = controladorPaletas.getJugadorDerecho();
        this.controladorPartida = controladorPaletas.getControladorPartida();

        // Actualiza la posición visual de las bolas
        this.temporizadorRepintado = new Timer(INTERVALO_REPINTADO_MS, e -> repintarBolas());
        this.temporizadorRepintado.start();
    }

    //Cambia la dificultad del juego
    public void cambiarDificultad(Dificultad nueva) {
        this.dificultad = nueva;
        if (generador != null) {
            generador.cambiarDificultad(nueva);
        }
    }

   
    // Control de la partida
    

    public void iniciar() {
        // Detiene el generador anterior
        detenerGeneradorSiExiste();
        // Elimina las bolas existentes
        limpiarBolas();

        partidaActiva = true;

        // Crea un nuevo generador de bolas
        generador = new GeneradorBolas(this, dificultad);
        hiloGenerador = new Thread(generador, "generador-bolas");
        hiloGenerador.setDaemon(true);
        hiloGenerador.start();
    }

    public void reiniciar() {
        iniciar();
    }

    public void detener() {
        // Finaliza la partida
        partidaActiva = false;
        detenerGeneradorSiExiste();
        bolas.forEach(Bola::detener);
    }

    private void detenerGeneradorSiExiste() {
        // Detiene el generador si existe
        if (generador != null) {
            generador.detener();
        }
        if (hiloGenerador != null) {
            hiloGenerador.interrupt();
        }
    }

    private void limpiarBolas() {
        // Detiene y elimina todas las bolas
        bolas.forEach(Bola::detener);
        bolas.clear();
        SwingUtilities.invokeLater(() -> {
            vistasPorBola.values().forEach(panelJuego::remove);
            vistasPorBola.clear();
            panelJuego.repaint();
            panelJuego.revalidate();
            panelJuego.repaint(); 
        });
    }

    private void repintarBolas() {
        // Actualiza la posición visual de cada bola
        for (Bola bola : bolas) {
            VistaBola vista = vistasPorBola.get(bola);
            if (vista != null) {
                vista.actualizarPosicion();
            }
        }
    }

   
    // Implementación de EntornoJuego
    
    @Override
    public int getAncho() {
        return ANCHO_CANCHA;
    }

    @Override
    public int getAlto() {
        return ALTO_CANCHA;
    }

    @Override
    public Paleta getPaletaIzquierda() {
        return paletaIzquierda;
    }

    @Override
    public Paleta getPaletaDerecha() {
        return paletaDerecha;
    }

    @Override
    public boolean isPausado() {
        return controladorPartida != null && controladorPartida.estaPausado();
    }

    @Override
    public boolean isPartidaActiva() {
        return partidaActiva;
    }

    @Override
    public int cantidadBolasActivas() {
        return bolas.size();
    }

    @Override
    public void registrarPunto(int jugador, int puntos) {
        // Suma puntos al jugador correspondiente
        if (jugador == 1) {
            jugadorIzquierdo.sumarPuntos(puntos);
            ventana.actualizarPuntosIzquierdo(jugadorIzquierdo.obtenerPuntos());
        } else {
            jugadorDerecho.sumarPuntos(puntos);
            ventana.actualizarPuntosDerecho(jugadorDerecho.obtenerPuntos());
        }
    }

    @Override
    public void agregarBola(Bola bola) {
        // Agrega una nueva bola al juego
        bolas.add(bola);
        SwingUtilities.invokeLater(() -> {
            VistaBola vista = new VistaBola(bola);
            vistasPorBola.put(bola, vista);
            panelJuego.add(vista);
            panelJuego.setComponentZOrder(vista, 0);
            panelJuego.revalidate();
            panelJuego.repaint(); 
        });
    }

    @Override
    public void eliminarBola(Bola bola) {
        // Elimina una bola del juego
        bolas.remove(bola);
        SwingUtilities.invokeLater(() -> {
            VistaBola vista = vistasPorBola.remove(bola);
            if (vista != null) {
                panelJuego.remove(vista);
                panelJuego.repaint();
                panelJuego.revalidate();
                panelJuego.repaint(); 
            }
        });
    }

    @Override
    public void congelarPaleta(int jugadorAfectado, long milisegundos) {
        // Congela la paleta del jugador indicado
        Paleta objetivo = (jugadorAfectado == 1) ? paletaIzquierda : paletaDerecha;
        objetivo.congelar(milisegundos);
    }
}