package com.arias.juegoparejas.administracion.model;

import java.io.Serializable;

public class ImagenCarta implements Serializable {
    private int id;
    private String nombre;
    private String rutaArchivo;
    private byte[] datos;

    public ImagenCarta(int id, String nombre, String rutaArchivo, byte[] datos) {
        this.id = id;
        this.nombre = nombre;
        this.rutaArchivo = rutaArchivo;
        this.datos = datos;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getRutaArchivo() { return rutaArchivo; }
    public byte[] getDatos() { return datos; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setDatos(byte[] datos) { this.datos = datos; }

    @Override
    public String toString() { return nombre; }
}