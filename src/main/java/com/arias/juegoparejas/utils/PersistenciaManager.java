package com.arias.juegoparejas.utils;

import java.io.*;

public class PersistenciaManager {

    public static void guardar(Object objeto, String rutaArchivo) {
        try {
            File file = new File(rutaArchivo);
            file.getParentFile().mkdirs();
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file));
            oos.writeObject(objeto);
            oos.close();
        } catch (IOException e) {
            System.out.println("Error guardando: " + e.getMessage());
        }
    }

    public static Object cargar(String rutaArchivo) {
        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream(rutaArchivo));
            Object obj = ois.readObject();
            ois.close();
            return obj;
        } catch (IOException | ClassNotFoundException e) {
            return null;
        }
    }
}