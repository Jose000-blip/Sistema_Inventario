package com.example.controlador;

import java.util.List;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JOptionPane;

import com.example.modelo.Inventario;
import com.example.modelo.Producto;
import com.example.vista.PanelInventario;

public class ControladorInventario {
    private PanelInventario vista;
    private Inventario inventario;
    private Producto productoSeleccionado;

    public ControladorInventario(PanelInventario vista) {
        this.vista = vista;
        this.inventario = Inventario.getInstance();
        inicializar();
    }

    private void inicializar() {
        cargarProductos();
        configurarEventos();
        System.out.println("✓ ControladorInventario inicializado");
    }

    public void cargarProductos() {
        vista.getModeloTabla().setRowCount(0);
        
        for (Producto p : inventario.getProductos()) {
            Object[] fila = {
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                String.format("$%.2f", p.getPrecio()),
                p.getStock(),
                p.getCategoria()
            };
            vista.getModeloTabla().addRow(fila);
        }
    }

    public void agregarProducto() {
        try {
            String nombre = vista.getTxtNombre().getText().trim();
            String descripcion = vista.getTxtDescripcion().getText().trim();
            String precioTexto = vista.getTxtPrecio().getText().trim();
            int stock = (Integer) vista.getSpinnerStock().getValue();
            String categoria = (String) vista.getCmbCategoria().getSelectedItem();

            if (nombre.isEmpty() || descripcion.isEmpty() || precioTexto.isEmpty()) {
                JOptionPane.showMessageDialog(vista, "Todos los campos son obligatorios", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double precio = Double.parseDouble(precioTexto);
            if (precio <= 0) {
                JOptionPane.showMessageDialog(vista, "El precio debe ser mayor a 0", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Producto producto = new Producto(nombre, descripcion, precio, stock, categoria);
            inventario.agregarProducto(producto);
            cargarProductos();
            limpiarFormulario();
            JOptionPane.showMessageDialog(vista, "Producto agregado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(vista, "El precio debe ser un número válido", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void editarProducto() {
        if (productoSeleccionado == null) {
            JOptionPane.showMessageDialog(vista, "Selecciona un producto para editar", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String nombre = vista.getTxtNombre().getText().trim();
            String descripcion = vista.getTxtDescripcion().getText().trim();
            String precioTexto = vista.getTxtPrecio().getText().trim();
            int stock = (Integer) vista.getSpinnerStock().getValue();
            String categoria = (String) vista.getCmbCategoria().getSelectedItem();

            double precio = Double.parseDouble(precioTexto);
            if (precio <= 0) {
                JOptionPane.showMessageDialog(vista, "El precio debe ser mayor a 0", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            productoSeleccionado.setNombre(nombre);
            productoSeleccionado.setDescripcion(descripcion);
            productoSeleccionado.setPrecio(precio);
            productoSeleccionado.setStock(stock);
            productoSeleccionado.setCategoria(categoria);

            cargarProductos();
            limpiarFormulario();
            JOptionPane.showMessageDialog(vista, "Producto actualizado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(vista, "El precio debe ser un número válido", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void eliminarProducto() {
        if (productoSeleccionado == null) {
            JOptionPane.showMessageDialog(vista, "Selecciona un producto para eliminar", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(vista,
            "¿Estás seguro de eliminar: " + productoSeleccionado.getNombre() + "?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {
            inventario.eliminarProducto(productoSeleccionado.getId());
            cargarProductos();
            limpiarFormulario();
            JOptionPane.showMessageDialog(vista, "Producto eliminado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void buscarProductos() {
        String termino = vista.getTxtBuscar().getText().trim();
        
        if (termino.isEmpty()) {
            cargarProductos();
            return;
        }

        vista.getModeloTabla().setRowCount(0);
        List<Producto> resultados = inventario.buscarProductosPorNombre(termino);

        for (Producto p : resultados) {
            Object[] fila = {
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                String.format("$%.2f", p.getPrecio()),
                p.getStock(),
                p.getCategoria()
            };
            vista.getModeloTabla().addRow(fila);
        }
    }

    private void seleccionarProductoDeTabla() {
        int fila = vista.getTablaProductos().getSelectedRow();
        
        if (fila >= 0) {
            int id = (Integer) vista.getModeloTabla().getValueAt(fila, 0);
            productoSeleccionado = inventario.buscarProducto(id);

            if (productoSeleccionado != null) {
                vista.getTxtNombre().setText(productoSeleccionado.getNombre());
                vista.getTxtDescripcion().setText(productoSeleccionado.getDescripcion());
                vista.getTxtPrecio().setText(String.valueOf(productoSeleccionado.getPrecio()));
                vista.getSpinnerStock().setValue(productoSeleccionado.getStock());
                
                for (int i = 0; i < vista.getCmbCategoria().getItemCount(); i++) {
                    if (vista.getCmbCategoria().getItemAt(i).equals(productoSeleccionado.getCategoria())) {
                        vista.getCmbCategoria().setSelectedIndex(i);
                        break;
                    }
                }
            }
        }
    }

    private void limpiarFormulario() {
        vista.getTxtNombre().setText("");
        vista.getTxtDescripcion().setText("");
        vista.getTxtPrecio().setText("");
        vista.getSpinnerStock().setValue(0);
        vista.getCmbCategoria().setSelectedIndex(0);
        vista.getTxtBuscar().setText("");
        productoSeleccionado = null;
        vista.getTablaProductos().clearSelection();
    }

    private void configurarEventos() {
        vista.getBtnAgregar().addActionListener(e -> agregarProducto());
        vista.getBtnEditar().addActionListener(e -> editarProducto());
        vista.getBtnEliminar().addActionListener(e -> eliminarProducto());
        vista.getBtnLimpiar().addActionListener(e -> limpiarFormulario());
        vista.getBtnBuscar().addActionListener(e -> buscarProductos());

        vista.getTablaProductos().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarProductoDeTabla();
            }
        });

        vista.getTxtBuscar().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                buscarProductos();
            }
        });
    }
}