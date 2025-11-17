package com.example.vista;

import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame {
    private JPanel panelSidebar;
    private JPanel panelContenido;
    private JButton btnInventario, btnPOS, btnReportes, btnSalir;
    private JLabel lblUsuario, lblEstadisticas;

    public VentanaPrincipal() {
        setTitle("SynchroSale - Sistema de Inventario y Ventas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 800);
        setLocationRelativeTo(null);
        setResizable(false);

        inicializarUI();
        setVisible(true);
    }

    private void inicializarUI() {
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(15, 25, 34));

        crearSidebar();
        crearPanelContenido();

        getContentPane().add(panelSidebar, BorderLayout.WEST);
        getContentPane().add(panelContenido, BorderLayout.CENTER);
    }

    private void crearSidebar() {
        panelSidebar = new JPanel();
        panelSidebar.setLayout(new BoxLayout(panelSidebar, BoxLayout.Y_AXIS));
        panelSidebar.setBackground(new Color(255, 255, 255));
        panelSidebar.setPreferredSize(new Dimension(250, 800));
        panelSidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(200, 200, 200)));

        JPanel panelLogo = new JPanel();
        panelLogo.setLayout(new BoxLayout(panelLogo, BoxLayout.Y_AXIS));
        panelLogo.setBackground(Color.WHITE);
        panelLogo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelLogo.setMaximumSize(new Dimension(250, 100));

        JLabel lblLogo = new JLabel("SynchroSale");
        lblLogo.setFont(new Font("Arial", Font.BOLD, 20));
        lblLogo.setForeground(new Color(19, 127, 236));
        panelLogo.add(lblLogo);

        JLabel lblSubtitulo = new JLabel("Inventory & Sales");
        lblSubtitulo.setFont(new Font("Arial", Font.PLAIN, 11));
        lblSubtitulo.setForeground(new Color(150, 150, 150));
        panelLogo.add(lblSubtitulo);

        panelSidebar.add(panelLogo);

        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new BoxLayout(panelBotones, BoxLayout.Y_AXIS));
        panelBotones.setBackground(Color.WHITE);
        panelBotones.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        btnInventario = crearBotonMenu("📦 Inventario", true);
        btnPOS = crearBotonMenu("🛒 Punto de Venta", false);
        btnReportes = crearBotonMenu("📊 Reportes", false);

        panelBotones.add(btnInventario);
        panelBotones.add(Box.createVerticalStrut(10));
        panelBotones.add(btnPOS);
        panelBotones.add(Box.createVerticalStrut(10));
        panelBotones.add(btnReportes);
        panelBotones.add(Box.createVerticalGlue());

        btnSalir = crearBotonMenu("🚪 Salir", false);
        panelBotones.add(btnSalir);

        panelSidebar.add(panelBotones);

        JPanel panelUsuario = new JPanel();
        panelUsuario.setLayout(new BoxLayout(panelUsuario, BoxLayout.Y_AXIS));
        panelUsuario.setBackground(Color.WHITE);
        panelUsuario.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));
        panelUsuario.setMaximumSize(new Dimension(250, 80));

        lblUsuario = new JLabel("👤 Admin");
        lblUsuario.setFont(new Font("Arial", Font.BOLD, 12));
        lblUsuario.setForeground(new Color(50, 50, 50));
        lblUsuario.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        panelUsuario.add(lblUsuario);

        panelSidebar.add(panelUsuario);
    }

    private JButton crearBotonMenu(String texto, boolean activo) {
        JButton boton = new JButton(texto);
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.setMaximumSize(new Dimension(220, 45));
        boton.setMinimumSize(new Dimension(220, 45));
        boton.setPreferredSize(new Dimension(220, 45));
        boton.setFont(new Font("Arial", Font.PLAIN, 13));
        boton.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (activo) {
            boton.setBackground(new Color(19, 127, 236));
            boton.setForeground(Color.WHITE);
        } else {
            boton.setBackground(Color.WHITE);
            boton.setForeground(new Color(100, 100, 100));
        }

        return boton;
    }

    private void crearPanelContenido() {
        panelContenido = new JPanel();
        panelContenido.setLayout(new CardLayout());
        panelContenido.setBackground(new Color(246, 247, 248));
    }

    public JPanel getPanelContenido() {
        return panelContenido;
    }

    public JButton getBtnInventario() {
        return btnInventario;
    }

    public JButton getBtnPOS() {
        return btnPOS;
    }

    public JButton getBtnReportes() {
        return btnReportes;
    }

    public JButton getBtnSalir() {
        return btnSalir;
    }

    public void actualizarEstadisticas(String texto) {
        lblEstadisticas.setText(texto);
    }
}