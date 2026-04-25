package com.arias.juegoparejas.juego.view;

import com.arias.juegoparejas.administracion.controller.AdministracionController;
import com.arias.juegoparejas.administracion.view.AdminView;
import com.arias.juegoparejas.juego.controller.JuegoController;

import javax.swing.*;
import java.awt.*;

public class MenuPrincipalView extends JFrame {

    private AdministracionController adminController;
    private JuegoController juegoController;

    public MenuPrincipalView(AdministracionController adminController, JuegoController juegoController) {
        this.adminController = adminController;
        this.juegoController = juegoController;
        initUI();
    }

    private void initUI() {
        setTitle("Juego de Parejas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal con fondo degradado
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 23, 42),
                        getWidth(), getHeight(), new Color(30, 58, 138));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Título
        JLabel titulo = new JLabel("JUEGO DE PAREJAS", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titulo.setForeground(new Color(250, 204, 21));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        panel.add(titulo, gbc);

        // Subtítulo
        JLabel subtitulo = new JLabel("Pon a prueba tu memoria", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        subtitulo.setForeground(new Color(148, 163, 184));
        gbc.gridy = 1;
        panel.add(subtitulo, gbc);

        // Botón Jugar
        JButton btnJugar = crearBoton("JUGAR", new Color(37, 99, 235), new Color(29, 78, 216));
        gbc.gridy = 2;
        panel.add(btnJugar, gbc);

        // Botón Administración
        JButton btnAdmin = crearBoton("ADMINISTRACIÓN", new Color(79, 70, 229), new Color(67, 56, 202));
        gbc.gridy = 3;
        panel.add(btnAdmin, gbc);

        // Botón Salir
        JButton btnSalir = crearBoton("SALIR", new Color(220, 38, 38), new Color(185, 28, 28));
        gbc.gridy = 4;
        panel.add(btnSalir, gbc);

        // Acciones
        btnJugar.addActionListener(e -> {
            InicioJuegoView inicioView = new InicioJuegoView(adminController, juegoController, this);
            inicioView.setVisible(true);
            setVisible(false);
        });

        btnAdmin.addActionListener(e -> {
            AdminView adminView = new AdminView(adminController, this);
            adminView.setVisible(true);
            setVisible(false);
        });

        btnSalir.addActionListener(e -> System.exit(0));

        add(panel);
    }

    private JButton crearBoton(String texto, Color colorNormal, Color colorHover) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(Color.WHITE);
        btn.setBackground(colorNormal);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(300, 50));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(colorHover); }
            public void mouseExited(java.awt.event.MouseEvent e) { btn.setBackground(colorNormal); }
        });
        return btn;
    }
}