package com.example.controlador;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.example.modelo.Inventario;
import com.example.vista.PanelInventario;
import com.example.vista.PanelPOS;
import com.example.vista.PanelReportes;
import com.example.vista.VentanaPrincipal;

public class ControladorPrincipal {
    private VentanaPrincipal ventanaPrincipal;
    @SuppressWarnings("unused")
    private Inventario inventario;
    
    private PanelInventario panelInventario;
    private PanelPOS panelPOS;
    private PanelReportes panelReportes;
    
    @SuppressWarnings("unused")
    private ControladorInventario controladorInventario;
    @SuppressWarnings("unused")
    private ControladorPos controladorPOS;
    private ControladorReportes controladorReportes;

    public ControladorPrincipal(VentanaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
        this.inventario = Inventario.getInstance();
        inicializar();
    }

    private void inicializar() {
        crearPaneles();
        configurarEventos();
        mostrarPanel("Inventario");
        System.out.println("✓ ControladorPrincipal inicializado");
    }

    private void crearPaneles() {
        JPanel panelContenido = ventanaPrincipal.getPanelContenido();
        panelContenido.setLayout(new java.awt.CardLayout());

        panelInventario = new PanelInventario();
        panelPOS = new PanelPOS();
        panelReportes = new PanelReportes();

        panelContenido.add(panelInventario, "Inventario");
        panelContenido.add(panelPOS, "POS");
        panelContenido.add(panelReportes, "Reportes");

        controladorInventario = new ControladorInventario(panelInventario);
        controladorPOS = new ControladorPos(panelPOS);
        controladorReportes = new ControladorReportes(panelReportes);
    }

    private void configurarEventos() {
        ventanaPrincipal.getBtnInventario().addActionListener(e -> {
            mostrarPanel("Inventario");
            activarBoton("Inventario");
        });

        ventanaPrincipal.getBtnPOS().addActionListener(e -> {
            mostrarPanel("POS");
            activarBoton("POS");
        });

        ventanaPrincipal.getBtnReportes().addActionListener(e -> {
            mostrarPanel("Reportes");
            activarBoton("Reportes");
            controladorReportes.cargarEstadisticas();
        });

        ventanaPrincipal.getBtnSalir().addActionListener(e -> {
            int respuesta = JOptionPane.showConfirmDialog(ventanaPrincipal,
                "¿Estás seguro de que deseas salir?",
                "Confirmar salida",
                JOptionPane.YES_NO_OPTION);
            if (respuesta == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
    }

    private void mostrarPanel(String nombre) {
        java.awt.CardLayout cl = (java.awt.CardLayout) ventanaPrincipal.getPanelContenido().getLayout();
        cl.show(ventanaPrincipal.getPanelContenido(), nombre);
    }

    private void activarBoton(String boton) {
        java.awt.Color colorActivo = new java.awt.Color(19, 127, 236);
        java.awt.Color colorInactivo = java.awt.Color.WHITE;

        ventanaPrincipal.getBtnInventario().setBackground(colorInactivo);
        ventanaPrincipal.getBtnInventario().setForeground(new java.awt.Color(100, 100, 100));

        ventanaPrincipal.getBtnPOS().setBackground(colorInactivo);
        ventanaPrincipal.getBtnPOS().setForeground(new java.awt.Color(100, 100, 100));

        ventanaPrincipal.getBtnReportes().setBackground(colorInactivo);
        ventanaPrincipal.getBtnReportes().setForeground(new java.awt.Color(100, 100, 100));

        switch (boton) {
            case "Inventario":
                ventanaPrincipal.getBtnInventario().setBackground(colorActivo);
                ventanaPrincipal.getBtnInventario().setForeground(java.awt.Color.WHITE);
                break;
            case "POS":
                ventanaPrincipal.getBtnPOS().setBackground(colorActivo);
                ventanaPrincipal.getBtnPOS().setForeground(java.awt.Color.WHITE);
                break;
            case "Reportes":
                ventanaPrincipal.getBtnReportes().setBackground(colorActivo);
                ventanaPrincipal.getBtnReportes().setForeground(java.awt.Color.WHITE);
                break;
        }
    }
}