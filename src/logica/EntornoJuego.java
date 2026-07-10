package logica;

import modelo.Paleta;



public interface EntornoJuego {

    int getAncho();

    int getAlto();

    Paleta getPaletaIzquierda();

    Paleta getPaletaDerecha();

    boolean isPausado();

    boolean isPartidaActiva();

    // Cantidad de bolas activas en este momento 
    int cantidadBolasActivas();

    // jugador: 1 = izquierdo, 2 = derecho
    void registrarPunto(int jugador, int puntos);

    // Registra una bola recién creada
    void agregarBola(Bola bola);

    // Quita una bola que ya salió del área de juego 
    void eliminarBola(Bola bola);

    // Aplica el efecto de congelamiento sobre la paleta del jugador indicado 
    void congelarPaleta(int jugadorAfectado, long milisegundos);
}
