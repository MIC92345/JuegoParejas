package com.arias.juegoparejas.juego.model;

import com.arias.juegoparejas.administracion.model.ImagenCarta;
import java.io.Serializable;

public class Carta implements Serializable {
    private int id;
    private ImagenCarta imagen;
    private boolean estaVolteada;
    private boolean estaEmparejada;

    public Carta(int id, ImagenCarta imagen) {
        this.id = id;
        this.imagen = imagen;
        this.estaVolteada = false;
        this.estaEmparejada = false;
    }

    public int getId() { return id; }
    public ImagenCarta getImagen() { return imagen; }
    public boolean isEstaVolteada() { return estaVolteada; }
    public boolean isEstaEmparejada() { return estaEmparejada; }

    public void voltear() { this.estaVolteada = !this.estaVolteada; }
    public void setEstaEmparejada(boolean estaEmparejada) { this.estaEmparejada = estaEmparejada; }
    public void setEstaVolteada(boolean estaVolteada) { this.estaVolteada = estaVolteada; }
}