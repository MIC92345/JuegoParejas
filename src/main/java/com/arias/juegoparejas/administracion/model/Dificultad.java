package com.arias.juegoparejas.administracion.model;

import java.io.Serializable;

public class Dificultad implements Serializable {
    private int id;
    private String nombre;
    private int numParejas;
    private int tiempoSegundos;
    private int valorPuntosPorPareja;

    public Dificultad(int id, String nombre, int numParejas, int tiempoSegundos, int valorPuntosPorPareja) {
        this.id = id;
        this.nombre = nombre;
        this.numParejas = numParejas;
        this.tiempoSegundos = tiempoSegundos;
        this.valorPuntosPorPareja = valorPuntosPorPareja;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public int getNumParejas() { return numParejas; }
    public int getTiempoSegundos() { return tiempoSegundos; }
    public int getValorPuntosPorPareja() { return valorPuntosPorPareja; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setNumParejas(int numParejas) { this.numParejas = numParejas; }
    public void setTiempoSegundos(int tiempoSegundos) { this.tiempoSegundos = tiempoSegundos; }
    public void setValorPuntosPorPareja(int v) { this.valorPuntosPorPareja = v; }

    @Override
    public String toString() { return nombre; }
}