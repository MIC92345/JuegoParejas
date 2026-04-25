package com.arias.juegoparejas.administracion.model;

import java.io.Serializable;

public class RankingEntry implements Serializable {
    private String nickname;
    private int tiempoSegundos;
    private int puntosTotales;
    private int dificultadId;

    public RankingEntry(String nickname, int tiempoSegundos, int puntosTotales, int dificultadId) {
        this.nickname = nickname;
        this.tiempoSegundos = tiempoSegundos;
        this.puntosTotales = puntosTotales;
        this.dificultadId = dificultadId;
    }

    public String getNickname() { return nickname; }
    public int getTiempoSegundos() { return tiempoSegundos; }
    public int getPuntosTotales() { return puntosTotales; }
    public int getDificultadId() { return dificultadId; }

    public void setPuntosTotales(int puntosTotales) { this.puntosTotales = puntosTotales; }
    public void setTiempoSegundos(int tiempoSegundos) { this.tiempoSegundos = tiempoSegundos; }
}