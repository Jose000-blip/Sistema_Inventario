package com.example.vista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PanelPOS extends JPanel {
    private JTextField txtBuscarProducto;
    private JSpinner spinnerCantidad;
    private JComboBox<String> cmbClientes;
    private JButton btnAgregarCarrito, btnQuitarItem, btnProcesarVenta, btnLimpiarCarrito;
    private JTable tablaCarrito;
    private DefaultTableModel modeloCarrito;
    private JLabel lblSubtotal, lblIVA, lblTotal;

    public PanelPOS() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(246, 247, 248));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(crearPanelArriba(), BorderLayout.NORTH);
        add(crearPanelCentro(), BorderLayout.CENTER);
        add(crearPanelTotales(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelArriba() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Buscar Producto"));

        panel.add(new JLabel("Producto: "));
        txtBuscarProducto = new JTextField(20);
        panel.add(txtBuscarProducto);

        panel.add(Box.createHorizontalStrut(10));
        panel.add(new JLabel("Cantidad: "));
        spinnerCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        panel.add(spinnerCantidad);

        panel.add(Box.createHorizontalStrut(10));
        btnAgregarCarrito = new JButton("Agregar al Carrito");
        btnAgregarCarrito.setBackground(new Color(19, 127, 236));
        btnAgregarCarrito.setForeground(Color.WHITE);
        btnAgregarCarrito.setFont(new Font("Arial", Font.BOLD, 12));
        btnAgregarCarrito.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnAgregarCarrito.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAgregarCarrito.setFocusPainted(false);
        btnAgregarCarrito.setContentAreaFilled(true);
        btnAgregarCarrito.setBorderPainted(false);
        btnAgregarCarrito.setPreferredSize(new Dimension(150, 32));
        btnAgregarCarrito.setOpaque(true);
        panel.add(btnAgregarCarrito);

        return panel;
    }

    private JPanel crearPanelCentro() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(246, 247, 248));

        JPanel panelCarrito = new JPanel(new BorderLayout());
        panelCarrito.setBackground(Color.WHITE);
        panelCarrito.setBorder(BorderFactory.createTitledBorder("Carrito de Compra"));

        String[] columnas = {"Producto", "Cantidad", "P. Unitario", "Subtotal"};
        modeloCarrito = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaCarrito = new JTable(modeloCarrito);
        tablaCarrito.setRowHeight(25);
        tablaCarrito.setFont(new Font("Arial", Font.PLAIN, 11));

        JScrollPane scrollPane = new JScrollPane(tablaCarrito);
        panelCarrito.add(scrollPane, BorderLayout.CENTER);

        JPanel panelBotonesCarrito = new JPanel();
        panelBotonesCarrito.setLayout(new BoxLayout(panelBotonesCarrito, BoxLayout.X_AXIS));
        btnQuitarItem = new JButton("Quitar Item");
        btnLimpiarCarrito = new JButton("Limpiar Carrito");
        panelBotonesCarrito.add(btnQuitarItem);
        panelBotonesCarrito.add(Box.createHorizontalStrut(5));
        panelBotonesCarrito.add(btnLimpiarCarrito);
        panelCarrito.add(panelBotonesCarrito, BorderLayout.SOUTH);

        JPanel panelCliente = new JPanel();
        panelCliente.setLayout(new BoxLayout(panelCliente, BoxLayout.X_AXIS));
        panelCliente.setBackground(Color.WHITE);
        panelCliente.setBorder(BorderFactory.createTitledBorder("Cliente"));
        panelCliente.add(new JLabel("Seleccionar Cliente: "));
        cmbClientes = new JComboBox<>();
        panelCliente.add(cmbClientes);

        panel.add(panelCarrito, BorderLayout.CENTER);
        panel.add(panelCliente, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelTotales() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Totales"));

        JPanel filaTotales = new JPanel();
        filaTotales.setLayout(new BoxLayout(filaTotales, BoxLayout.X_AXIS));
        filaTotales.setBackground(Color.WHITE);

        lblSubtotal = new JLabel("Subtotal: $0.00");
        lblSubtotal.setFont(new Font("Arial", Font.BOLD, 12));
        filaTotales.add(lblSubtotal);

        filaTotales.add(Box.createHorizontalStrut(30));

        lblIVA = new JLabel("IVA (16%): $0.00");
        lblIVA.setFont(new Font("Arial", Font.BOLD, 12));
        filaTotales.add(lblIVA);

        filaTotales.add(Box.createHorizontalStrut(30));

        lblTotal = new JLabel("TOTAL: $0.00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblTotal.setForeground(new Color(19, 127, 236));
        filaTotales.add(lblTotal);

        panel.add(filaTotales);

        JPanel panelBoton = new JPanel();
        panelBoton.setLayout(new BoxLayout(panelBoton, BoxLayout.X_AXIS));
        panelBoton.setBackground(Color.WHITE);
        panelBoton.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        btnProcesarVenta = new JButton("PROCESAR VENTA");
        btnProcesarVenta.setBackground(new Color(34, 197, 94));
        btnProcesarVenta.setForeground(Color.WHITE);
        btnProcesarVenta.setFont(new Font("Arial", Font.BOLD, 13));
        btnProcesarVenta.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnProcesarVenta.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnProcesarVenta.setFocusPainted(false);
        btnProcesarVenta.setContentAreaFilled(true);
        btnProcesarVenta.setBorderPainted(false);
        btnProcesarVenta.setPreferredSize(new Dimension(200, 40));
        btnProcesarVenta.setOpaque(true);
        panelBoton.add(Box.createHorizontalGlue());
        panelBoton.add(btnProcesarVenta);
        panelBoton.add(Box.createHorizontalGlue());
        panel.add(panelBoton);

        return panel;
    }

    public JTextField getTxtBuscarProducto() { return txtBuscarProducto; }
    public JSpinner getSpinnerCantidad() { return spinnerCantidad; }
    public JComboBox<String> getCmbClientes() { return cmbClientes; }
    public JButton getBtnAgregarCarrito() { return btnAgregarCarrito; }
    public JButton getBtnQuitarItem() { return btnQuitarItem; }
    public JButton getBtnProcesarVenta() { return btnProcesarVenta; }
    public JButton getBtnLimpiarCarrito() { return btnLimpiarCarrito; }
    public JTable getTablaCarrito() { return tablaCarrito; }
    public DefaultTableModel getModeloCarrito() { return modeloCarrito; }
    public JLabel getLblSubtotal() { return lblSubtotal; }
    public JLabel getLblIVA() { return lblIVA; }
    public JLabel getLblTotal() { return lblTotal; }
}