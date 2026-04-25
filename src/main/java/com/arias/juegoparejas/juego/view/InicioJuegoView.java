package com.arias.juegoparejas.juego.view;

import com.arias.juegoparejas.administracion.controller.AdministracionController;
import com.arias.juegoparejas.administracion.model.Dificultad;
import com.arias.juegoparejas.juego.controller.JuegoController;

import javax.swing.*;
import java.awt.*;

public class InicioJuegoView extends JFrame {

    private AdministracionController adminController;
    private JuegoController juegoController;
    private JFrame parent;
    private JTextField txtNickname;
    private JComboBox<Dificultad> cbDificultad;

    public InicioJuegoView(AdministracionController adminController, JuegoController juegoController, JFrame parent) {
        this.adminController = adminController;
        this.juegoController = juegoController;
        this.parent = parent;
        initUI();
    }

    private void initUI() {
        setTitle("Iniciar Juego");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 420);
        setLocationRelativeTo(null);
        setResizable(false);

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
        gbc.insets = new Insets(12, 20, 12, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Título
        JLabel titulo = new JLabel("INICIAR PARTIDA", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(new Color(250, 204, 21));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titulo, gbc);

        // Nickname
        JLabel lblNick = new JLabel("Tu Nickname:");
        lblNick.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNick.setForeground(Color.WHITE);
        gbc.gridy = 1; gbc.gridwidth = 1; gbc.gridx = 0;
        panel.add(lblNick, gbc);

        txtNickname = new JTextField();
        txtNickname.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtNickname.setPreferredSize(new Dimension(200, 38));
        txtNickname.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(99, 102, 241), 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        gbc.gridx = 1;
        panel.add(txtNickname, gbc);

        // Dificultad
        JLabel lblDif = new JLabel("Dificultad:");
        lblDif.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblDif.setForeground(Color.WHITE);
        gbc.gridy = 2; gbc.gridx = 0;
        panel.add(lblDif, gbc);

        cbDificultad = new JComboBox<>();
        for (Dificultad d : adminController.getDificultades()) {
            cbDificultad.addItem(d);
        }
        cbDificultad.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cbDificultad.setPreferredSize(new Dimension(200, 38));
        gbc.gridx = 1;
        panel.add(cbDificultad, gbc);

        // Info dificultad
        JLabel lblInfo = new JLabel("", SwingConstants.CENTER);
        lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblInfo.setForeground(new Color(148, 163, 184));
        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(lblInfo, gbc);

        cbDificultad.addActionListener(e -> {
            Dificultad d = (Dificultad) cbDificultad.getSelectedItem();
            if (d != null) lblInfo.setText("Parejas: " + d.getNumParejas() + "  |  Tiempo: " + d.getTiempoSegundos() + "s  |  Puntos/pareja: " + d.getValorPuntosPorPareja());
        });
        if (cbDificultad.getItemCount() > 0) cbDificultad.setSelectedIndex(0);

        // Botón Jugar
        JButton btnJugar = crearBoton("JUGAR", new Color(37, 99, 235), new Color(29, 78, 216));
        gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(btnJugar, gbc);

        // Botón Volver
        JButton btnVolver = crearBoton("← VOLVER", new Color(75, 85, 99), new Color(55, 65, 81));
        gbc.gridy = 5;
        panel.add(btnVolver, gbc);

        btnJugar.addActionListener(e -> {
            String nickname = txtNickname.getText().trim();
            if (nickname.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Por favor ingresa un nickname.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Dificultad dificultad = (Dificultad) cbDificultad.getSelectedItem();
            if (dificultad == null) dificultad = adminController.getDificultades().get(0);

            if (adminController.getImagenes().size() < dificultad.getNumParejas()) {
                JOptionPane.showMessageDialog(this, "No hay suficientes imágenes. Ve a Administración y carga al menos " + dificultad.getNumParejas() + " imágenes.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean ok = juegoController.iniciarPartida(nickname, dificultad);
            if (ok) {
                TableroView tablero = new TableroView(adminController, juegoController, parent);
                tablero.setVisible(true);
                dispose();
            }
        });

        btnVolver.addActionListener(e -> {
            parent.setVisible(true);
            dispose();
        });

        add(panel);
    }

    private JButton crearBoton(String texto, Color colorNormal, Color colorHover) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setBackground(colorNormal);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(300, 45));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(colorHover); }
            public void mouseExited(java.awt.event.MouseEvent e) { btn.setBackground(colorNormal); }
        });
        return btn;
    }
}