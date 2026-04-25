package com.arias.juegoparejas.juego.controller;

import com.arias.juegoparejas.administracion.controller.AdministracionController;
import com.arias.juegoparejas.administracion.model.Dificultad;
import com.arias.juegoparejas.administracion.model.ImagenCarta;
import com.arias.juegoparejas.administracion.model.RankingEntry;
import com.arias.juegoparejas.juego.model.Carta;
import com.arias.juegoparejas.juego.model.Jugador;
import com.arias.juegoparejas.juego.model.Partida;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JuegoController {

    private AdministracionController adminController;
    private Partida partida;
    private Jugador jugador;
    private Carta primeraCartaSeleccionada;
    private boolean esperandoSegundaCarta;

    public JuegoController(AdministracionController adminController) {
        this.adminController = adminController;
        this.esperandoSegundaCarta = false;
    }

    public boolean iniciarPartida(String nickname, Dificultad dificultad) {
        if (nickname == null || nickname.trim().isEmpty()) return false;
        if (jugador == null) {
            jugador = new Jugador(nickname);
        }
        List<Carta> cartas = generarCartas(dificultad);
        if (cartas == null) return false;
        partida = new Partida(jugador, dificultad, cartas);
        primeraCartaSeleccionada = null;
        esperandoSegundaCarta = false;
        return true;
    }

    private List<Carta> generarCartas(Dificultad dificultad) {
        List<ImagenCarta> imagenesDisponibles = adminController.getImagenes();
        if (imagenesDisponibles.size() < dificultad.getNumParejas()) return null;

        List<ImagenCarta> seleccionadas = new ArrayList<>(imagenesDisponibles);
        Collections.shuffle(seleccionadas);
        seleccionadas = seleccionadas.subList(0, dificultad.getNumParejas());

        List<Carta> cartas = new ArrayList<>();
        int idCarta = 0;
        for (ImagenCarta img : seleccionadas) {
            cartas.add(new Carta(idCarta++, img));
            cartas.add(new Carta(idCarta++, img));
        }
        Collections.shuffle(cartas);
        return cartas;
    }

    public int voltearCarta(int index) {
        // Retorna: 0=volteada esperando, 1=pareja encontrada, 2=no coinciden, -1=error
        if (partida == null || esperandoSegundaCarta) return -1;
        Carta carta = partida.getCartas().get(index);
        if (carta.isEstaEmparejada() || carta.isEstaVolteada()) return -1;

        carta.setEstaVolteada(true);

        if (primeraCartaSeleccionada == null) {
            primeraCartaSeleccionada = carta;
            return 0;
        } else {
            esperandoSegundaCarta = true;
            if (primeraCartaSeleccionada.getImagen().getId() == carta.getImagen().getId()) {
                primeraCartaSeleccionada.setEstaEmparejada(true);
                carta.setEstaEmparejada(true);
                partida.agregarPuntaje(partida.getDificultad().getValorPuntosPorPareja());
                jugador.agregarPuntaje(partida.getDificultad().getValorPuntosPorPareja());
                primeraCartaSeleccionada = null;
                esperandoSegundaCarta = false;
                return 1;
            } else {
                return 2;
            }
        }
    }

    public void ocultarCartasNoEmparejadas() {
        if (partida == null) return;
        for (Carta c : partida.getCartas()) {
            if (!c.isEstaEmparejada()) c.setEstaVolteada(false);
        }
        primeraCartaSeleccionada = null;
        esperandoSegundaCarta = false;
    }

    public boolean juegoCompletado() {
        if (partida == null) return false;
        return partida.getCartas().stream().allMatch(Carta::isEstaEmparejada);
    }

    public void finalizarPartida(int tiempoSegundos) {
        if (partida == null) return;
        partida.setTiempoTranscurrido(tiempoSegundos);
        jugador.incrementarPartidas();
        RankingEntry entry = new RankingEntry(
                jugador.getNickname(),
                tiempoSegundos,
                partida.getPuntaje(),
                partida.getDificultad().getId()
        );
        adminController.agregarRanking(entry);
    }

    public void reiniciarJuego() {
        if (jugador != null) jugador.reiniciar();
        partida = null;
        primeraCartaSeleccionada = null;
        esperandoSegundaCarta = false;
    }

    public void continuarJuego(Dificultad dificultad) {
        if (jugador == null) return;
        List<Carta> cartas = generarCartas(dificultad);
        if (cartas == null) return;
        partida = new Partida(jugador, dificultad, cartas);
        primeraCartaSeleccionada = null;
        esperandoSegundaCarta = false;
    }

    public Partida getPartida() { return partida; }
    public Jugador getJugador() { return jugador; }
    public AdministracionController getAdminController() { return adminController; }
}