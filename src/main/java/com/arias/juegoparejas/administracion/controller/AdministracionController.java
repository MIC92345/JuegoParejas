package com.arias.juegoparejas.administracion.controller;

import com.arias.juegoparejas.administracion.model.Dificultad;
import com.arias.juegoparejas.administracion.model.ImagenCarta;
import com.arias.juegoparejas.administracion.model.RankingEntry;
import com.arias.juegoparejas.utils.PersistenciaManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class AdministracionController {

    private static final String RUTA_DIFICULTADES = "datos/dificultades.dat";
    private static final String RUTA_IMAGENES = "datos/imagenes.dat";
    private static final String RUTA_RANKING = "datos/ranking.dat";

    private List<Dificultad> dificultades;
    private List<ImagenCarta> imagenes;
    private List<RankingEntry> ranking;
    private int nextIdDificultad = 1;
    private int nextIdImagen = 1;

    public AdministracionController() {
        dificultades = new ArrayList<>();
        imagenes = new ArrayList<>();
        ranking = new ArrayList<>();
        cargarDatos();

        if (dificultades.isEmpty()) {
            dificultades.add(new Dificultad(nextIdDificultad++, "Fácil", 4, 120, 10));
            dificultades.add(new Dificultad(nextIdDificultad++, "Normal", 6, 90, 20));
            dificultades.add(new Dificultad(nextIdDificultad++, "Difícil", 8, 60, 30));
            dificultades.add(new Dificultad(nextIdDificultad++, "Extremo", 10, 45, 50));
            guardarDatos();
        }
    }

    public void agregarDificultad(Dificultad d) {
        int nuevoId = obtenerSiguienteId();
        d = new Dificultad(nuevoId, d.getNombre(), d.getNumParejas(), d.getTiempoSegundos(), d.getValorPuntosPorPareja());
        dificultades.add(d);
        guardarDatos();
    }

    private int obtenerSiguienteId() {
        int id = 1;
        while (true) {
            final int candidato = id;
            boolean existe = dificultades.stream().anyMatch(d -> d.getId() == candidato);
            if (!existe) return candidato;
            id++;
        }
    }

    public void eliminarDificultad(int id) {
        dificultades.removeIf(d -> d.getId() == id);
        guardarDatos();
    }

    public ImagenCarta cargarImagen(String ruta) {
        try {
            byte[] datos = Files.readAllBytes(Paths.get(ruta));
            String nombre = Paths.get(ruta).getFileName().toString();
            ImagenCarta img = new ImagenCarta(nextIdImagen++, nombre, ruta, datos);
            imagenes.add(img);
            guardarDatos();
            return img;
        } catch (IOException e) {
            System.out.println("Error cargando imagen: " + e.getMessage());
            return null;
        }
    }

    public void eliminarImagen(int id) {
        imagenes.removeIf(img -> img.getId() == id);
        guardarDatos();
    }

    public List<RankingEntry> getRanking(int dificultadId) {
        return ranking.stream()
                .filter(r -> r.getDificultadId() == dificultadId)
                .sorted(Comparator.comparingInt(RankingEntry::getTiempoSegundos))
                .limit(10)
                .collect(Collectors.toList());
    }

    public void agregarRanking(RankingEntry entry) {
        ranking.add(entry);
        guardarDatos();
    }

    public boolean nicknameExiste(String nickname) {
        return ranking.stream().anyMatch(r -> r.getNickname().equalsIgnoreCase(nickname));
    }

    public List<Dificultad> getDificultades() { return dificultades; }
    public List<ImagenCarta> getImagenes() { return imagenes; }

    public void guardarDatos() {
        PersistenciaManager.guardar(dificultades, RUTA_DIFICULTADES);
        PersistenciaManager.guardar(imagenes, RUTA_IMAGENES);
        PersistenciaManager.guardar(ranking, RUTA_RANKING);
    }

    @SuppressWarnings("unchecked")
    public void cargarDatos() {
        Object d = PersistenciaManager.cargar(RUTA_DIFICULTADES);
        Object i = PersistenciaManager.cargar(RUTA_IMAGENES);
        Object r = PersistenciaManager.cargar(RUTA_RANKING);
        if (d != null) { dificultades = (List<Dificultad>) d; nextIdDificultad = dificultades.stream().mapToInt(Dificultad::getId).max().orElse(0) + 1; }
        if (i != null) { imagenes = (List<ImagenCarta>) i; nextIdImagen = imagenes.stream().mapToInt(ImagenCarta::getId).max().orElse(0) + 1; }
        if (r != null) ranking = (List<RankingEntry>) r;
    }
}