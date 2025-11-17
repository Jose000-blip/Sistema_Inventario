package com.example.vista;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PanelInventario extends JPanel {
    private JTextField txtNombre, txtDescripcion, txtPrecio, txtBuscar;
    private JSpinner spinnerStock;
    private JComboBox<String> cmbCategoria;
    private JButton btnAgregar, btnEditar, btnEliminar, btnLimpiar, btnBuscar;
    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;

    public PanelInventario() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(246, 247, 248));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(crearPanelFormulario(), BorderLayout.NORTH);
        add(crearPanelTabla(), BorderLayout.CENTER);
    }

    private JPanel crearPanelFormulario() {
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BorderLayout(10, 15));
        panelPrincipal.setBackground(Color.WHITE);
        panelPrincipal.setBorder(BorderFactory.createTitledBorder("Datos del Producto"));
        panelPrincipal.setPreferredSize(new Dimension(0, 200));

        // Panel de campos
        JPanel panelCampos = new JPanel();
        panelCampos.setLayout(new GridLayout(3, 4, 15, 15));
        panelCampos.setBackground(Color.WHITE);
        panelCampos.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Fila 1
        panelCampos.add(crearLabelCampo("Nombre:"));
        txtNombre = crearTextField();
        panelCampos.add(txtNombre);

        panelCampos.add(crearLabelCampo("Descripción:"));
        txtDescripcion = crearTextField();
        panelCampos.add(txtDescripcion);

        // Fila 2
        panelCampos.add(crearLabelCampo("Precio:"));
        txtPrecio = crearTextField();
        panelCampos.add(txtPrecio);

        panelCampos.add(crearLabelCampo("Stock:"));
        spinnerStock = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
        spinnerStock.setPreferredSize(new Dimension(100, 25));
        panelCampos.add(spinnerStock);

        // Fila 3
        panelCampos.add(crearLabelCampo("Categoría:"));
        cmbCategoria = new JComboBox<>(new String[]{"Electrónica", "Accesorios", "Audio", "Otros"});
        cmbCategoria.setPreferredSize(new Dimension(100, 25));
        panelCampos.add(cmbCategoria);

        panelCampos.add(crearLabelCampo("Buscar:"));
        JPanel panelBusqueda = new JPanel(new BorderLayout(5, 0));
        panelBusqueda.setBackground(Color.WHITE);
        txtBuscar = crearTextField();
        btnBuscar = new JButton("🔍");
        btnBuscar.setPreferredSize(new Dimension(40, 25));
        panelBusqueda.add(txtBuscar, BorderLayout.CENTER);
        panelBusqueda.add(btnBuscar, BorderLayout.EAST);
        panelCampos.add(panelBusqueda);

        // Panel de botones
        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new BoxLayout(panelBotones, BoxLayout.X_AXIS));
        panelBotones.setBackground(Color.WHITE);
        panelBotones.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        btnAgregar = crearBoton("➕ Agregar", new Color(34, 197, 94));
        btnEditar = crearBoton("✏️ Editar", new Color(59, 130, 246));
        btnEliminar = crearBoton("🗑️ Eliminar", new Color(239, 68, 68));
        btnLimpiar = crearBoton("🔄 Limpiar", new Color(107, 114, 128));

        panelBotones.add(btnAgregar);
        panelBotones.add(Box.createHorizontalStrut(10));
        panelBotones.add(btnEditar);
        panelBotones.add(Box.createHorizontalStrut(10));
        panelBotones.add(btnEliminar);
        panelBotones.add(Box.createHorizontalStrut(10));
        panelBotones.add(btnLimpiar);
        panelBotones.add(Box.createHorizontalGlue());

        panelPrincipal.add(panelCampos, BorderLayout.CENTER);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

        return panelPrincipal;
    }

    private JLabel crearLabelCampo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setForeground(new Color(50, 50, 50));
        return label;
    }

    private JTextField crearTextField() {
        JTextField txt = new JTextField();
        txt.setFont(new Font("Arial", Font.PLAIN, 12));
        txt.setPreferredSize(new Dimension(100, 25));
        return txt;
    }

    private JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Arial", Font.BOLD, 11));
        boton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setFocusPainted(false);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(false);
        boton.setPreferredSize(new Dimension(120, 32));
        boton.setOpaque(true);
        return boton;
    }

    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Productos Registrados"));

        String[] columnas = {"ID", "Nombre", "Descripción", "Precio", "Stock", "Categoría"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaProductos = new JTable(modeloTabla);
        tablaProductos.setRowHeight(28);
        tablaProductos.setFont(new Font("Arial", Font.PLAIN, 11));
        tablaProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaProductos.setGridColor(new Color(220, 220, 220));
        
        JScrollPane scrollPane = new JScrollPane(tablaProductos);
        scrollPane.setPreferredSize(new Dimension(0, 300));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    public JTextField getTxtNombre() { return txtNombre; }
    public JTextField getTxtDescripcion() { return txtDescripcion; }
    public JTextField getTxtPrecio() { return txtPrecio; }
    public JTextField getTxtBuscar() { return txtBuscar; }
    public JSpinner getSpinnerStock() { return spinnerStock; }
    public JComboBox<String> getCmbCategoria() { return cmbCategoria; }
    public JButton getBtnAgregar() { return btnAgregar; }
    public JButton getBtnEditar() { return btnEditar; }
    public JButton getBtnEliminar() { return btnEliminar; }
    public JButton getBtnLimpiar() { return btnLimpiar; }
    public JButton getBtnBuscar() { return btnBuscar; }
    public JTable getTablaProductos() { return tablaProductos; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }
}