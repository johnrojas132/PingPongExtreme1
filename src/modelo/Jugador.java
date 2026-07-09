/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author Chess
 */
public class Jugador {
      //Nombre del Jugador
    private final String nombre;
    
    //Puntos del jugador
    private final AtomicInteger puntos = new AtomicInteger(0);
    
    //cantidad de rondas ganadas
    private int rondasGanadas = 0;
    
    //Constructor que recibe el nombre del jugador
    public Jugador(String nombre) {
        this.nombre = nombre;
    }
    
    //Devuelve el nombre del jugador
    public String getNombre() { return nombre; }
    
    //Suma o resta puntos
    public void sumarPuntos(int cantidad) {
        puntos.addAndGet(cantidad); 
    }
    //Reinicia las rondas ganadas=0
    public void reiniciarRondas() { rondasGanadas = 0; }
    
    //Devuelve los puntos actuales
    public int obtenerPuntos() { return puntos.get(); }
    //Reinicia los puntos = a 0
    public void reiniciarPuntos() { puntos.set(0); }
    
    //Suma una ronda ganda
    public void sumarRondaGanada() { rondasGanadas++; }
    //Devuelve la cantidad de rondas ganadas
    public int obtenerRondasGanadas() { return rondasGanadas; }

    
}
