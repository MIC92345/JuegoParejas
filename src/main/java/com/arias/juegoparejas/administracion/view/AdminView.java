package com.arias.juegoparejas.administracion.view;

import com.arias.juegoparejas.administracion.controller.AdministracionController;
import com.arias.juegoparejas.administracion.model.Dificultad;
import com.arias.juegoparejas.administracion.model.ImagenCarta;
import com.arias.juegoparejas.administracion.model.RankingEntry;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class AdminView extends JFrame {

    private AdministracionController adminController;
    private JFrame parent;
    private JTabbedPane tabbedPane;
    private JComboBox<Dificultad> cbDifRanking;

    private static final Color COLOR_FONDO = new Color(15, 23, 42);
    private static final Color COLOR_PANEL = new Color(30, 41, 59);
    private static final Color COLOR_ACENTO = new Color(250, 204, 21);
    private static final Color COLOR_AZUL = new Color(37, 99, 235);

    public AdminView(AdministracionController adminController, JFrame parent) {
        this.adminController = adminController;
        this.parent = parent;
        initUI();
    }

    private void initUI() {
        setTitle("⚙ Administración");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 600);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_FONDO);
        setLayout(new BorderLayout());

        // Título
        JLabel titulo = new JLabel("PANEL DE ADMINISTRACIÓN", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(COLOR_ACENTO);
        titulo.setBorder(new EmptyBorder(15, 0, 10, 0));
        titulo.setOpaque(true);
        titulo.setBackground(COLOR_PANEL);
        add(titulo, BorderLayout.NORTH);

        // Tabs
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(new Color(30, 41, 59));
        tabbedPane.setForeground(new Color(15, 23, 42));
        UIManager.put("TabbedPane.selected", COLOR_AZUL);
        tabbedPane.addTab("Imágenes", crearPanelImagenes());
        tabbedPane.addTab("Dificultades", crearPanelDificultades());
        tabbedPane.addTab("Ranking", crearPanelRanking());
        add(tabbedPane, BorderLayout.CENTER);

        // Botón volver
        JButton btnVolver = crearBoton("← VOLVER AL MENÚ", new Color(75, 85, 99), new Color(55, 65, 81));
        btnVolver.addActionListener(e -> {
            parent.setVisible(true);
            dispose();
        });
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        panelSur.setBackground(COLOR_PANEL);
        panelSur.add(btnVolver);
        add(panelSur, BorderLayout.SOUTH);
    }

    // ===================== PANEL IMÁGENES =====================
    private JPanel crearPanelImagenes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        DefaultListModel<String> modelo = new DefaultListModel<>();
        JList<String> lista = new JList<>(modelo);
        lista.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lista.setBackground(COLOR_PANEL);
        lista.setForeground(Color.WHITE);
        lista.setSelectionBackground(COLOR_AZUL);
        lista.setBorder(new EmptyBorder(5, 10, 5, 10));

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(99, 102, 241), 1));
        panel.add(scroll, BorderLayout.CENTER);

        actualizarListaImagenes(modelo);

        // Preview
        JLabel lblPreview = new JLabel("Vista previa", SwingConstants.CENTER);
        lblPreview.setPreferredSize(new Dimension(150, 150));
        lblPreview.setOpaque(true);
        lblPreview.setBackground(Color.WHITE);
        lblPreview.setForeground(new Color(148, 163, 184));
        lblPreview.setBorder(BorderFactory.createLineBorder(new Color(99, 102, 241), 1));
        panel.add(lblPreview, BorderLayout.EAST);

        lista.addListSelectionListener(e -> {
            int idx = lista.getSelectedIndex();
            if (idx >= 0 && idx < adminController.getImagenes().size()) {
                ImagenCarta img = adminController.getImagenes().get(idx);
                try {
                    ImageIcon icon = new ImageIcon(img.getDatos());
                    Image scaled = icon.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH);
                    lblPreview.setIcon(new ImageIcon(scaled));
                    lblPreview.setText("");
                } catch (Exception ex) {
                    lblPreview.setIcon(null);
                    lblPreview.setText("Sin preview");
                }
            }
        });

        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelBotones.setBackground(COLOR_FONDO);

        JButton btnCargar = crearBoton("Cargar Imagen", COLOR_AZUL, new Color(29, 78, 216));
        JButton btnEliminar = crearBoton("Eliminar", new Color(220, 38, 38), new Color(185, 28, 28));

        btnCargar.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Imágenes (PNG, JPG, JPEG, GIF)", "png", "jpg", "jpeg", "gif"));
            fc.setAcceptAllFileFilterUsed(false);
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File archivo = fc.getSelectedFile();
                String nombre = archivo.getName().toLowerCase();
                if (!nombre.endsWith(".png") && !nombre.endsWith(".jpg") &&
                        !nombre.endsWith(".jpeg") && !nombre.endsWith(".gif")) {
                    JOptionPane.showMessageDialog(this,
                            "Archivo no permitido.\nSolo se aceptan: PNG, JPG, JPEG, GIF",
                            "Formato inválido", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                ImagenCarta img = adminController.cargarImagen(archivo.getAbsolutePath());
                if (img != null) {
                    actualizarListaImagenes(modelo);
                    JOptionPane.showMessageDialog(this, "Imagen cargada: " + img.getNombre());
                }
            }
        });

        btnEliminar.addActionListener(e -> {
            int idx = lista.getSelectedIndex();
            if (idx >= 0) {
                ImagenCarta img = adminController.getImagenes().get(idx);
                adminController.eliminarImagen(img.getId());
                actualizarListaImagenes(modelo);
                lblPreview.setIcon(null);
                lblPreview.setText("Vista previa");
            }
        });

        panelBotones.add(btnCargar);
        panelBotones.add(btnEliminar);
        panel.add(panelBotones, BorderLayout.SOUTH);

        return panel;
    }

    private void actualizarListaImagenes(DefaultListModel<String> modelo) {
        modelo.clear();
        for (ImagenCarta img : adminController.getImagenes()) {
            modelo.addElement("🖼 " + img.getNombre());
        }
    }

    // ===================== PANEL DIFICULTADES =====================
    private JPanel crearPanelDificultades() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] columnas = {"ID", "Nombre", "Parejas", "Tiempo (s)", "Pts/Pareja"};
        DefaultTableModel modeloTabla = new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modeloTabla);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setBackground(new Color(30, 41, 59));
        tabla.setForeground(Color.WHITE);
        tabla.setOpaque(true);
        tabla.getTableHeader().setOpaque(true);
        tabla.getTableHeader().setBackground(new Color(30, 58, 138));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setBackground(new Color(30, 58, 138));
        tabla.setSelectionBackground(COLOR_AZUL);
        tabla.setRowHeight(30);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabla.getTableHeader().setBackground(new Color(30, 58, 138));
        tabla.setGridColor(new Color(99, 102, 241));
        tabla.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(99, 102, 241), 1));
        scroll.getViewport().setBackground(new Color(30, 41, 59));
        panel.add(scroll, BorderLayout.CENTER);

        actualizarTablaDificultades(modeloTabla);

        // Formulario
        JPanel formPanel = new JPanel(new GridLayout(2, 5, 8, 8));
        formPanel.setBackground(COLOR_FONDO);
        formPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JTextField txtNombre = crearTextField("Nombre");
        JTextField txtParejas = crearTextField("Parejas");
        JTextField txtTiempo = crearTextField("Tiempo (s)");
        JTextField txtPuntos = crearTextField("Pts/Pareja");

        JButton btnAgregar = crearBoton("Agregar", new Color(4, 120, 87), new Color(2, 100, 70));
        JButton btnEliminar = crearBoton("Eliminar", new Color(220, 38, 38), new Color(185, 28, 28));

        formPanel.add(txtNombre);
        formPanel.add(txtParejas);
        formPanel.add(txtTiempo);
        formPanel.add(txtPuntos);
        formPanel.add(btnAgregar);
        formPanel.add(new JLabel());
        formPanel.add(new JLabel());
        formPanel.add(new JLabel());
        formPanel.add(new JLabel());
        formPanel.add(btnEliminar);

        panel.add(formPanel, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> {
            try {
                String nombre = txtNombre.getText().trim();
                if (nombre.isEmpty() || nombre.equals("Nombre")) {
                    JOptionPane.showMessageDialog(this, "El nombre no puede estar vacío.", "Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int parejas;
                int tiempo;
                int puntos;

                try {
                    parejas = Integer.parseInt(txtParejas.getText().trim());
                    if (parejas <= 0) throw new NumberFormatException();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Parejas debe ser un número entero mayor a 0.\nNo se permiten decimales, ceros ni negativos.",
                            "Valor inválido", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    tiempo = Integer.parseInt(txtTiempo.getText().trim());
                    if (tiempo <= 0) throw new NumberFormatException();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Tiempo debe ser un número entero mayor a 0.\nNo se permiten decimales, ceros ni negativos.",
                            "Valor inválido", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    puntos = Integer.parseInt(txtPuntos.getText().trim());
                    if (puntos <= 0) throw new NumberFormatException();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Pts/Pareja debe ser un número entero mayor a 0.\nNo se permiten decimales, ceros ni negativos.",
                            "Valor inválido", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Dificultad d = new Dificultad(0, nombre, parejas, tiempo, puntos);
                adminController.agregarDificultad(d);
                actualizarTablaDificultades(modeloTabla);
                if (cbDifRanking != null) {
                    cbDifRanking.addItem(adminController.getDificultades()
                            .get(adminController.getDificultades().size() - 1));
                }
                txtNombre.setText("Nombre");
                txtNombre.setForeground(new Color(148, 163, 184));
                txtParejas.setText("Parejas");
                txtParejas.setForeground(new Color(148, 163, 184));
                txtTiempo.setText("Tiempo (s)");
                txtTiempo.setForeground(new Color(148, 163, 184));
                txtPuntos.setText("Pts/Pareja");
                txtPuntos.setForeground(new Color(148, 163, 184));

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Por favor completa todos los campos correctamente.", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnEliminar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila >= 0) {
                int id = (int) modeloTabla.getValueAt(fila, 0);
                adminController.eliminarDificultad(id);
                actualizarTablaDificultades(modeloTabla);
            }
        });

        return panel;
    }

    private void actualizarTablaDificultades(DefaultTableModel modelo) {
        modelo.setRowCount(0);
        for (Dificultad d : adminController.getDificultades()) {
            modelo.addRow(new Object[]{d.getId(), d.getNombre(), d.getNumParejas(), d.getTiempoSegundos(), d.getValorPuntosPorPareja()});
        }
    }

    // ===================== PANEL RANKING =====================
    private JPanel crearPanelRanking() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        cbDifRanking = new JComboBox<>();
        JComboBox<Dificultad> cbDif = cbDifRanking;
        for (Dificultad d : adminController.getDificultades()) cbDif.addItem(d);
        cbDif.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cbDif.setBackground(COLOR_PANEL);
        cbDif.setForeground(Color.WHITE);

        JPanel panelTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTop.setBackground(COLOR_FONDO);
        JLabel lblFiltro = new JLabel("Dificultad: ");
        lblFiltro.setForeground(Color.WHITE);
        lblFiltro.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panelTop.add(lblFiltro);
        panelTop.add(cbDif);
        panel.add(panelTop, BorderLayout.NORTH);

        String[] columnas = {"#", "Nickname", "Tiempo", "Puntos"};
        DefaultTableModel modeloTabla = new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modeloTabla);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setBackground(COLOR_PANEL);
        tabla.setForeground(Color.WHITE);
        tabla.setSelectionBackground(COLOR_AZUL);
        tabla.setRowHeight(30);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabla.getTableHeader().setBackground(new Color(30, 58, 138));
        tabla.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(99, 102, 241), 1));
        scroll.getViewport().setBackground(new Color(30, 41, 59));
        panel.add(scroll, BorderLayout.CENTER);

        cbDif.addActionListener(e -> {
            Dificultad d = (Dificultad) cbDif.getSelectedItem();
            if (d != null) actualizarTablaRanking(modeloTabla, d.getId());
        });

        if (cbDif.getItemCount() > 0) {
            Dificultad d = (Dificultad) cbDif.getSelectedItem();
            actualizarTablaRanking(modeloTabla, d.getId());
        }

        return panel;
    }

    private void actualizarTablaRanking(DefaultTableModel modelo, int dificultadId) {
        modelo.setRowCount(0);
        List<RankingEntry> ranking = adminController.getRanking(dificultadId);
        for (int i = 0; i < ranking.size(); i++) {
            RankingEntry r = ranking.get(i);
            String medal = i == 0 ? "1." : i == 1 ? "2." : i == 2 ? "3." : (i + 1) + ".";
            modelo.addRow(new Object[]{medal, r.getNickname(),
                    String.format("%02d:%02d", r.getTiempoSegundos() / 60, r.getTiempoSegundos() % 60),
                    r.getPuntosTotales() + " pts"});
        }
    }

    // ===================== UTILIDADES =====================
    private JTextField crearTextField(String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(COLOR_PANEL);
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(99, 102, 241), 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        tf.setToolTipText(placeholder);
        tf.setText(placeholder);
        tf.setForeground(new Color(148, 163, 184));
        tf.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (tf.getText().equals(placeholder)) { tf.setText(""); tf.setForeground(Color.WHITE); }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (tf.getText().isEmpty()) { tf.setText(placeholder); tf.setForeground(new Color(148, 163, 184)); }
            }
        });
        return tf;
    }

    private JButton crearBoton(String texto, Color normal, Color hover) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(normal);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(java.awt.event.MouseEvent e) { btn.setBackground(normal); }
        });
        return btn;
    }
}