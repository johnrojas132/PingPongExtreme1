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
public class ControladorPaletas {
    //  Constantes configurables para las paletas y la cancha 
    private static final int ANCHO_PALETA = 12; 
    private static final int ALTO_PALETA = 60; 
    private static final int ALTO_CANCHA = 380; 
    private static final int ANCHO_CANCHA = 900; 
    private static final int MARGEN = 20; 
    private static final int VELOCIDAD_PX = 6; 
    private static final int INTERVALO_TIMER_MS = 15; 

// Referencias principales
    private final VentanaPrincipal ventana;  
    private final JPanel panelJuego; 

// Modelos de las paletas
    private final Paleta paletaIzquierda;
    private final Paleta paletaDerecha;

// Jugadores
    private final Jugador jugadorIzquierdo;
    private final Jugador jugadorDerecho;

// Vistas gráficas de las paletas
    private final VistaPaleta vistaPaletaIzquierda;
    private final VistaPaleta vistaPaletaDerecha;

// Controlador de la lógica de la partida 
    private final ControladorPartida controladorPartida;

// Timer para actualizar el movimiento constantemente
    private final Timer timerMovimiento;

// Variables para saber qué teclas están presionadas
    private volatile boolean teclaWPresionada = false;
    private volatile boolean teclaSPresionada = false;
    private volatile boolean teclaArribaPresionada = false;
    private volatile boolean teclaAbajoPresionada = false;
    private volatile boolean teclasActivas = true;

    public ControladorPaletas(VentanaPrincipal ventana, String nombreIzquierdo, String nombreDerecho) {
        this.ventana = ventana;
        this.panelJuego = ventana.getPanelJuego();

        // Permite mover libremente los componentes dentro del panel
        panelJuego.setLayout(null);

        // Crear modelos de paletas centradas verticalmente
        int yInicial = (ALTO_CANCHA - ALTO_PALETA) / 2;
        this.paletaIzquierda = new Paleta(MARGEN);
        this.paletaDerecha = new Paleta(ANCHO_CANCHA - MARGEN - Paleta.ANCHO);

        // Crear jugadores
        this.jugadorIzquierdo = new Jugador(nombreIzquierdo);
        this.jugadorDerecho = new Jugador(nombreDerecho);

        // Crear vistas de las paletas y agregarlas al panel
        this.vistaPaletaIzquierda = new VistaPaleta(paletaIzquierda);
        this.vistaPaletaDerecha = new VistaPaleta(paletaDerecha);
        panelJuego.add(vistaPaletaIzquierda);
        panelJuego.add(vistaPaletaDerecha);

        // Asegura que las paletas estén al frente
        panelJuego.setComponentZOrder(vistaPaletaIzquierda, 0);
        panelJuego.setComponentZOrder(vistaPaletaDerecha, 0);

        // Crear controlador de la partida 
        this.controladorPartida = new ControladorPartida(
                jugadorIzquierdo,
                jugadorDerecho,
                new ControladorPartida.OyentePartida() {

            @Override
            public void onTemporizadorActualizado(int segundosRestantes) {
                // Aquí se puede actualizar un contador en pantalla

                ventana.actualizarTemporizador(segundosRestantes);

            }

            @Override
            public void onFinDeRonda(int numeroRonda, String resultadoRonda) {
                // Aquí se puede mostrar quién ganó la ronda
                JOptionPane.showMessageDialog(
                        ventana,
                        resultadoRonda
                );
            }

            @Override
            public void onFinDePartida(String nombreGanador, Jugador izquierdo, Jugador derecho) {
                // Aquí se muestra el ganador final
                JOptionPane.showMessageDialog(
                        null,
                        "Ganador: " + nombreGanador
                );
            }
        }
        );
        this.controladorPartida.establecerControladorPaletas(this);

        // Mostrar nombres de los jugadores en la interfaz
        ventana.establecerNombresJugadores(
                jugadorIzquierdo.getNombre(),
                jugadorDerecho.getNombre()
        );

        

        // Timer que mueve las paletas constantemente
        this.timerMovimiento = new Timer(INTERVALO_TIMER_MS, e -> moverPaletasYRepintar());
        this.timerMovimiento.start();
    }

    public void desactivarTeclado() {
        teclasActivas = false;
        teclaWPresionada = false;
        teclaSPresionada = false;
        teclaArribaPresionada = false;
        teclaAbajoPresionada = false;
    }
    public void presionarTecla(int codigo) {
    manejarTecla(codigo, true);
    }
    public void soltarTecla(int codigo) {
    manejarTecla(codigo, false);
    }

    public void reactivarTeclado() {
        teclasActivas = true;

        javax.swing.SwingUtilities.invokeLater(() -> ventana.requestFocusInWindow());

        // RESETEAR TECLAS
        teclaWPresionada = false;
        teclaSPresionada = false;
        teclaArribaPresionada = false;
        teclaAbajoPresionada = false;
    }

// Método para manejar qué tecla se presiona 
    private void manejarTecla(int codigo, boolean presionada) {
        if (!teclasActivas) {
            return;
        }
        if (codigo == Constante.TECLA_IZQ_ARRIBA) {
            teclaWPresionada = presionada;
        } else if (codigo == Constante.TECLA_IZQ_ABAJO) {
            teclaSPresionada = presionada;
        } else if (codigo == Constante.TECLA_DER_ARRIBA) {
            teclaArribaPresionada = presionada;
        } else if (codigo == Constante.TECLA_DER_ABAJO) {
            teclaAbajoPresionada = presionada;
        }
    }

// Mueve las paletas según las teclas presionadas y actualiza la vista
    private void moverPaletasYRepintar() {
        if (controladorPartida.estaPausado()) {
            return; 
        }

        if (teclaWPresionada) {
            paletaIzquierda.moverArriba();
        }
        if (teclaSPresionada) {
            paletaIzquierda.moverAbajo();
        }
        if (teclaArribaPresionada) {
            paletaDerecha.moverArriba();
        }
        if (teclaAbajoPresionada) {
            paletaDerecha.moverAbajo();
        }

        // Actualiza posición visual
        vistaPaletaIzquierda.actualizarPosicion();
        vistaPaletaDerecha.actualizarPosicion();
    }

// Getters 
    public ControladorPartida getControladorPartida() {
        return controladorPartida;
    }

    public Jugador getJugadorIzquierdo() {
        return jugadorIzquierdo;
    }

    public Jugador getJugadorDerecho() {
        return jugadorDerecho;
    }

    public Paleta getPaletaIzquierda() {
        return paletaIzquierda;
    }

    public Paleta getPaletaDerecha() {
        return paletaDerecha;
    }

    
}
