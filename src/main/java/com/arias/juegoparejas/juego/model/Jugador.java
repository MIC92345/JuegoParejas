package com.arias.juegoparejas.juego.model;

import java.io.Serializable;

public class Jugador implements Serializable {
    private String nickname;
    private int puntajeAcumulado;
    private int partidasConsecutivas;

    public Jugador(String nickname) {
        this.nickname = nickname;
        this.puntajeAcumulado = 0;
        this.partidasConsecutivas = 0;
    }

    public String getNickname() { return nickname; }
    public int getPuntajeAcumulado() { return puntajeAcumulado; }
    public int getPartidasConsecutivas() { return partidasConsecutivas; }

    public void agregarPuntaje(int puntos) { this.puntajeAcumulado += puntos; }
    public void incrementarPartidas() { this.partidasConsecutivas++; }
    public void reiniciar() {
        this.puntajeAcumulado = 0;
        this.partidasConsecutivas = 0;
    }

    @Override
    public String toString() { return nickname; }
}