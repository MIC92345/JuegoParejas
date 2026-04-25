package com.arias.juegoparejas.juego.view;

import com.arias.juegoparejas.administracion.controller.AdministracionController;
import com.arias.juegoparejas.administracion.model.Dificultad;
import com.arias.juegoparejas.juego.controller.JuegoController;
import com.arias.juegoparejas.juego.model.Carta;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

public class TableroView extends JFrame {

    private AdministracionController adminController;
    private JuegoController juegoController;
    private JFrame parent;
    private JPanel panelCartas;
    private JLabel lblTiempo;
    private JLabel lblPuntaje;
    private JLabel lblPartidas;
    private Timer cronometro;
    private int segundos = 0;
    private JButton[] botonesCartas;

    private static final Color COLOR_FONDO = new Color(15, 23, 42);
    private static final Color COLOR_CARTA_OCULTA = new Color(30, 58, 138);
    private static final Color COLOR_CARTA_HOVER = new Color(37, 99, 235);
    private static final Color COLOR_CARTA_EMPAREJADA = new Color(4, 120, 87);
    private static final Color COLOR_ACENTO = new Color(250, 204, 21);

    public TableroView(AdministracionController adminController, JuegoController juegoController, JFrame parent) {
        this.adminController = adminController;
        this.juegoController = juegoController;
        this.parent = parent;
        initUI();
        iniciarCronometro();
    }

    private void initUI() {
        setTitle("Juego de Parejas - " + juegoController.getJugador().getNickname());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_FONDO);
        setLayout(new BorderLayout(10, 10));

        // Panel superior (HUD)
        JPanel panelHUD = new JPanel(new GridLayout(1, 4, 10, 0));
        panelHUD.setBackground(new Color(30, 41, 59));
        panelHUD.setBorder(new EmptyBorder(12, 20, 12, 20));

        lblTiempo = crearLabelHUD("Tiempo: 00:00");
        lblPuntaje = crearLabelHUD("Pts: 0 pts");
        lblPartidas = crearLabelHUD("Partida 1");
        JLabel lblDif = crearLabelHUD("Nivel: " + juegoController.getPartida().getDificultad().getNombre());

        panelHUD.add(lblTiempo);
        panelHUD.add(lblPuntaje);
        panelHUD.add(lblPartidas);
        panelHUD.add(lblDif);
        add(panelHUD, BorderLayout.NORTH);

        // Panel de cartas
        panelCartas = new JPanel();
        panelCartas.setBackground(COLOR_FONDO);
        panelCartas.setBorder(new EmptyBorder(10, 20, 10, 20));
        add(panelCartas, BorderLayout.CENTER);

        // Panel inferior
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setBackground(new Color(30, 41, 59));

        JButton btnReiniciar = crearBoton("Reiniciar", new Color(220, 38, 38), new Color(185, 28, 28));
        JButton btnContinuar = crearBoton("Continuar", new Color(4, 120, 87), new Color(2, 100, 70));
        JButton btnMenu = crearBoton("Menú", new Color(75, 85, 99), new Color(55, 65, 81));

        panelBotones.add(btnReiniciar);
        panelBotones.add(btnContinuar);
        panelBotones.add(btnMenu);
        add(panelBotones, BorderLayout.SOUTH);

        btnReiniciar.addActionListener(e -> {
            cronometro.stop();
            juegoController.reiniciarJuego();
            parent.setVisible(true);
            dispose();
            InicioJuegoView inicio = new InicioJuegoView(adminController, juegoController, parent);
            inicio.setVisible(true);
            parent.setVisible(false);
        });

        btnContinuar.addActionListener(e -> {
            cronometro.stop();
            Dificultad dif = juegoController.getPartida().getDificultad();
            juegoController.continuarJuego(dif);
            segundos = 0;
            renderizarCartas();
            iniciarCronometro();
        });

        btnMenu.addActionListener(e -> {
            cronometro.stop();
            parent.setVisible(true);
            dispose();
        });

        renderizarCartas();
    }

    private void renderizarCartas() {
        panelCartas.removeAll();
        List<Carta> cartas = juegoController.getPartida().getCartas();
        int total = cartas.size();
        int cols = (int) Math.ceil(Math.sqrt(total));
        int rows = (int) Math.ceil((double) total / cols);
        panelCartas.setLayout(new GridLayout(rows, cols, 8, 8));

        botonesCartas = new JButton[total];

        for (int i = 0; i < total; i++) {
            final int index = i;
            Carta carta = cartas.get(i);

            JButton btn = new JButton();
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setFont(new Font("Segoe UI", Font.BOLD, 28));

            actualizarAparienciaCarta(btn, carta);

            btn.addActionListener(e -> manejarClickCarta(index));
            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    if (!carta.isEstaEmparejada() && !carta.isEstaVolteada())
                        btn.setBackground(COLOR_CARTA_HOVER);
                }
                public void mouseExited(java.awt.event.MouseEvent e) {
                    actualizarAparienciaCarta(btn, carta);
                }
            });

            botonesCartas[i] = btn;
            panelCartas.add(btn);
        }

        panelCartas.revalidate();
        panelCartas.repaint();
    }

    private void actualizarAparienciaCarta(JButton btn, Carta carta) {
        if (carta.isEstaEmparejada()) {
            btn.setBackground(COLOR_CARTA_EMPAREJADA);
            btn.setForeground(Color.WHITE);
            mostrarImagenEnBoton(btn, carta);
        } else if (carta.isEstaVolteada()) {
            btn.setBackground(new Color(99, 102, 241));
            btn.setForeground(Color.WHITE);
            mostrarImagenEnBoton(btn, carta);
        } else {
            btn.setBackground(COLOR_CARTA_OCULTA);
            btn.setForeground(COLOR_ACENTO);
            btn.setText("?");
            btn.setIcon(null);
        }
    }

    private void mostrarImagenEnBoton(JButton btn, Carta carta) {
        try {
            byte[] datos = carta.getImagen().getDatos();
            ImageIcon icon = new ImageIcon(datos);
            Image img = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            btn.setIcon(new ImageIcon(img));
            btn.setText("");
        } catch (Exception e) {
            btn.setText("★");
            btn.setIcon(null);
        }
    }

    private void manejarClickCarta(int index) {
        int resultado = juegoController.voltearCarta(index);
        if (resultado == -1) return;

        List<Carta> cartas = juegoController.getPartida().getCartas();
        actualizarAparienciaCarta(botonesCartas[index], cartas.get(index));
        lblPuntaje.setText("Pts: " + juegoController.getPartida().getPuntaje() + " pts");

        if (resultado == 2) {
            Timer timer = new Timer(900, e -> {
                juegoController.ocultarCartasNoEmparejadas();
                for (int i = 0; i < cartas.size(); i++) {
                    actualizarAparienciaCarta(botonesCartas[i], cartas.get(i));
                }
            });
            timer.setRepeats(false);
            timer.start();
        } else if (resultado == 1) {
            if (juegoController.juegoCompletado()) {
                cronometro.stop();
                juegoController.finalizarPartida(segundos);
                mostrarDialogoFin();
            }
        }
    }

    private void mostrarDialogoFin() {
        int puntaje = juegoController.getPartida().getPuntaje();
        int tiempo = segundos;
        String msg = "🎉 ¡Completaste el juego!\n\n" +
                "Puntaje: " + puntaje + " pts\n" +
                "Tiempo: " + formatearTiempo(tiempo) + "\n\n" +
                "¿Qué deseas hacer?";

        Object[] opciones = {"🔄 Reiniciar", "⏭ Continuar", "🏠 Menú"};
        int op = JOptionPane.showOptionDialog(this, msg, "¡Ganaste!",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, opciones, opciones[0]);

        if (op == 0) {
            juegoController.reiniciarJuego();
            parent.setVisible(true);
            dispose();
            InicioJuegoView inicio = new InicioJuegoView(adminController, juegoController, parent);
            inicio.setVisible(true);
            parent.setVisible(false);
        } else if (op == 1) {
            Dificultad dif = juegoController.getPartida().getDificultad();
            juegoController.continuarJuego(dif);
            segundos = 0;
            renderizarCartas();
            iniciarCronometro();
        } else {
            parent.setVisible(true);
            dispose();
        }
    }

    private void iniciarCronometro() {
        if (cronometro != null) cronometro.stop();
        cronometro = new Timer(1000, e -> {
            segundos++;
            lblTiempo.setText("Tiempo: " + formatearTiempo(segundos));
            int tiempoLimite = juegoController.getPartida().getDificultad().getTiempoSegundos();
            if (segundos >= tiempoLimite) {
                cronometro.stop();
                JOptionPane.showMessageDialog(this, "⏰ ¡Se acabó el tiempo!\nPuntaje: " + juegoController.getPartida().getPuntaje() + " pts", "Tiempo agotado", JOptionPane.WARNING_MESSAGE);
                parent.setVisible(true);
                dispose();
            }
        });
        cronometro.start();
    }

    private String formatearTiempo(int seg) {
        return String.format("%02d:%02d", seg / 60, seg % 60);
    }

    private JLabel crearLabelHUD(String texto) {
        JLabel lbl = new JLabel(texto, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private JButton crearBoton(String texto, Color normal, Color hover) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(normal);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 40));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(java.awt.event.MouseEvent e) { btn.setBackground(normal); }
        });
        return btn;
    }
}