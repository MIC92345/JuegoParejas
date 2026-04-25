package com.arias.juegoparejas;

import com.arias.juegoparejas.administracion.controller.AdministracionController;
import com.arias.juegoparejas.administracion.view.AdminView;
import com.arias.juegoparejas.juego.controller.JuegoController;
import com.arias.juegoparejas.juego.view.MenuPrincipalView;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            AdministracionController adminController = new AdministracionController();
            JuegoController juegoController = new JuegoController(adminController);
            MenuPrincipalView menu = new MenuPrincipalView(adminController, juegoController);
            menu.setVisible(true);
        });
    }
}