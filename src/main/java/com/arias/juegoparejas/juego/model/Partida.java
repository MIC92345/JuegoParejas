package com.arias.juegoparejas.juego.model;

import com.arias.juegoparejas.administracion.model.Dificultad;
import java.io.Serializable;
import java.util.List;

public class Partida implements Serializable {
    private Jugador jugador;
    private Dificultad dificultad;
    private List<Carta> cartas;
    private int tiempoTranscurrido;
    private int puntaje;

    public Partida(Jugador jugador, Dificultad dificultad, List<Carta> cartas) {
        this.jugador = jugador;
        this.dificultad = dificultad;
        this.cartas = cartas;
        this.tiempoTranscurrido = 0;
        this.puntaje = 0;
    }

    public Jugador getJugador() { return jugador; }
    public Dificultad getDificultad() { return dificultad; }
    public List<Carta> getCartas() { return cartas; }
    public int getTiempoTranscurrido() { return tiempoTranscurrido; }
    public int getPuntaje() { return puntaje; }

    public void setTiempoTranscurrido(int tiempo) { this.tiempoTranscurrido = tiempo; }
    public void agregarPuntaje(int puntos) { this.puntaje += puntos; }
    public void reiniciarPuntaje() { this.puntaje = 0; }
}