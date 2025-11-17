package com.example.vista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
public class PanelReportes extends JPanel {
    private JComboBox<String> cmbTipoReporte;
    private JButton btnGenerar;
    private JTable tablaReporte;
    private DefaultTableModel modeloReporte;
    private JLabel lblEstadisticas;

    public PanelReportes() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(246, 247, 248));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(crearPanelSeleccion(), BorderLayout.NORTH);
        add(crearPanelTabla(), BorderLayout.CENTER);
        add(crearPanelEstadisticas(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelSeleccion() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Seleccionar Reporte"));

        panel.add(new JLabel("Tipo de Reporte: "));
        cmbTipoReporte = new JComboBox<>(new String[]{
            "Seleccione un reporte",
            "Productos más vendidos",
            "Historial de ventas",
            "Productos con stock bajo",
            "Estadísticas generales",
            "Lista de productos",
            "Lista de clientes"
        });
        panel.add(cmbTipoReporte);

        panel.add(Box.createHorizontalStrut(20));

        btnGenerar = crearBoton("Generar Reporte", new Color(19, 127, 236));
        panel.add(btnGenerar);

        return panel;
    }

    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Resultados del Reporte"));

        String[] columnas = {"Columna 1", "Columna 2", "Columna 3", "Columna 4"};
        modeloReporte = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaReporte = new JTable(modeloReporte);
        tablaReporte.setRowHeight(25);
        tablaReporte.setFont(new Font("Arial", Font.PLAIN, 11));

        JScrollPane scrollPane = new JScrollPane(tablaReporte);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelEstadisticas() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Estadísticas Generales"));

        lblEstadisticas = new JLabel("Total Ventas: $0.00 | Productos Vendidos: 0 | Total Productos: 0");
        lblEstadisticas.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lblEstadisticas);

        return panel;
    }

    private JButton crearBoton(String texto, java.awt.Color color) {
        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Arial", Font.BOLD, 11));
        boton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setFocusPainted(false);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(false);
        boton.setPreferredSize(new Dimension(150, 32));
        boton.setOpaque(true);
        return boton;
    }

    public JComboBox<String> getCmbTipoReporte() { return cmbTipoReporte; }
    public JButton getBtnGenerar() { return btnGenerar; }
    public JTable getTablaReporte() { return tablaReporte; }
    public DefaultTableModel getModeloReporte() { return modeloReporte; }
    public JLabel getLblEstadisticas() { return lblEstadisticas; }
}