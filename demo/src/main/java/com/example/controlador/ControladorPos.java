package com.example.controlador;

import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;

import com.example.modelo.Cliente;
import com.example.modelo.Inventario;
import com.example.modelo.ItemVenta;
import com.example.modelo.Producto;
import com.example.modelo.Venta;
import com.example.vista.PanelPOS;

public class ControladorPos {
    private PanelPOS vista;
    private Inventario inventario;
    private List<ItemVenta> itemsCarrito;

    public ControladorPos(PanelPOS vista) {
        this.vista = vista;
        this.inventario = Inventario.getInstance();
        this.itemsCarrito = new ArrayList<>();
        inicializar();
    }

    private void inicializar() {
        cargarClientes();
        configurarEventos();
        calcularTotales();
        System.out.println("✓ ControladorPOS inicializado");
    }

    private void cargarClientes() {
        DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
        
        for (Cliente cliente : inventario.getClientes()) {
            modelo.addElement(cliente.getNombre());
        }
        
        vista.getCmbClientes().setModel(modelo);
    }

    public void agregarAlCarrito() {
        try {
            String nombreProducto = vista.getTxtBuscarProducto().getText().trim();
            
            if (nombreProducto.isEmpty()) {
                JOptionPane.showMessageDialog(vista, "Ingresa el nombre del producto", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Producto producto = null;
            for (Producto p : inventario.getProductos()) {
                if (p.getNombre().toLowerCase().contains(nombreProducto.toLowerCase())) {
                    producto = p;
                    break;
                }
            }

            if (producto == null) {
                JOptionPane.showMessageDialog(vista, "Producto no encontrado", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int cantidad = (Integer) vista.getSpinnerCantidad().getValue();
            
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(vista, "La cantidad debe ser mayor a 0", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (cantidad > producto.getStock()) {
                JOptionPane.showMessageDialog(vista, "Stock insuficiente. Disponible: " + producto.getStock(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            ItemVenta itemExistente = null;
            for (ItemVenta item : itemsCarrito) {
                if (item.getProducto().getId() == producto.getId()) {
                    itemExistente = item;
                    break;
                }
            }

            if (itemExistente != null) {
                int nuevaCantidad = itemExistente.getCantidad() + cantidad;
                if (nuevaCantidad > producto.getStock()) {
                    JOptionPane.showMessageDialog(vista, "Stock insuficiente para esa cantidad", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                itemExistente.setCantidad(nuevaCantidad);
            } else {
                itemsCarrito.add(new ItemVenta(producto, cantidad));
            }

            actualizarTablaCarrito();
            calcularTotales();
            vista.getTxtBuscarProducto().setText("");
            vista.getSpinnerCantidad().setValue(1);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(vista, "Error al agregar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void quitarDelCarrito() {
        int fila = vista.getTablaCarrito().getSelectedRow();
        
        if (fila >= 0) {
            itemsCarrito.remove(fila);
            actualizarTablaCarrito();
            calcularTotales();
        } else {
            JOptionPane.showMessageDialog(vista, "Selecciona un item para quitar", "Advertencia", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void actualizarTablaCarrito() {
        vista.getModeloCarrito().setRowCount(0);
        
        for (ItemVenta item : itemsCarrito) {
            Object[] fila = {
                item.getProducto().getNombre(),
                item.getCantidad(),
                String.format("$%.2f", item.getProducto().getPrecio()),
                String.format("$%.2f", item.getSubtotal())
            };
            vista.getModeloCarrito().addRow(fila);
        }
    }

    private void calcularTotales() {
        double subtotal = 0;
        
        for (ItemVenta item : itemsCarrito) {
            subtotal += item.getSubtotal();
        }
        
        double iva = subtotal * 0.16;
        double total = subtotal + iva;
        
        vista.getLblSubtotal().setText(String.format("Subtotal: $%.2f", subtotal));
        vista.getLblIVA().setText(String.format("IVA (16%%): $%.2f", iva));
        vista.getLblTotal().setText(String.format("TOTAL: $%.2f", total));
    }

    public void procesarVenta() {
        try {
            if (itemsCarrito.isEmpty()) {
                JOptionPane.showMessageDialog(vista, "El carrito está vacío", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String nombreCliente = (String) vista.getCmbClientes().getSelectedItem();
            if (nombreCliente == null || nombreCliente.isEmpty()) {
                JOptionPane.showMessageDialog(vista, "Selecciona un cliente", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Cliente cliente = null;
            for (Cliente c : inventario.getClientes()) {
                if (c.getNombre().equals(nombreCliente)) {
                    cliente = c;
                    break;
                }
            }

            if (cliente == null) {
                JOptionPane.showMessageDialog(vista, "Cliente no encontrado", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Venta venta = new Venta(cliente, new ArrayList<>(itemsCarrito));
            inventario.registrarVenta(venta);

            JOptionPane.showMessageDialog(vista, 
                "¡Venta procesada exitosamente!\n\n" +
                "ID Venta: " + venta.getId() + "\n" +
                "Total: $" + String.format("%.2f", venta.getTotal()),
                "Éxito", JOptionPane.INFORMATION_MESSAGE);

            limpiarCarrito();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(vista, "Error al procesar venta: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarCarrito() {
        itemsCarrito.clear();
        actualizarTablaCarrito();
        calcularTotales();
        vista.getTxtBuscarProducto().setText("");
        vista.getSpinnerCantidad().setValue(1);
        vista.getCmbClientes().setSelectedIndex(0);
    }

    private void configurarEventos() {
        vista.getBtnAgregarCarrito().addActionListener(e -> agregarAlCarrito());
        vista.getBtnQuitarItem().addActionListener(e -> quitarDelCarrito());
        vista.getBtnProcesarVenta().addActionListener(e -> procesarVenta());
        vista.getBtnLimpiarCarrito().addActionListener(e -> limpiarCarrito());
        vista.getTxtBuscarProducto().addActionListener(e -> agregarAlCarrito());
    }
}