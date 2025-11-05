package controlador;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import modelo.*;
import vista.VentanaVentas;
import utilidades.*;

/**
 * Controlador de la ventana de ventas
 * Maneja el proceso completo de venta
 * @author Dairo Narvaez
 */
public class ControladorVentas {
    
    private VentanaVentas ventana;
    private Inventario inventario;
    private DefaultTableModel modeloCarrito;
    private List<ItemVenta> itemsVenta;
    
    public ControladorVentas(VentanaVentas ventana) {
        this.ventana = ventana;
        this.inventario = Inventario.getInstance();
        this.itemsVenta = new ArrayList<>();
        inicializar();
    }
    
    /**
     * Inicializa el controlador
     */
    private void inicializar() {
        configurarTablaCarrito();
        cargarClientes();
        configurarEventos();
        calcularTotales();
        System.out.println("ControladorVentas inicializado");
    }
    
    /**
     * Configura la tabla del carrito
     */
    private void configurarTablaCarrito() {
        String[] columnas = {"Producto", "Cantidad", "P. Unitario", "Subtotal"};
        
        modeloCarrito = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        ventana.getTablaCarrito().setModel(modeloCarrito);
        ConfiguradorTablas.configurarTabla(ventana.getTablaCarrito());
    }
    
    /**
     * Carga los clientes en el ComboBox
     */
    private void cargarClientes() {
        DefaultComboBoxModel<Cliente> modelo = new DefaultComboBoxModel<>();
        modelo.addElement(null); // Opción vacía
        
        for (Cliente cliente : inventario.getClientes()) {
            modelo.addElement(cliente);
        }
        
        ventana.getComboClientes().setModel(modelo); // Corregido el error tipográfico
    }
    
    /**
     * Busca un producto y lo agrega al carrito
     */
    public void agregarAlCarrito() {
        try {
            String nombreProducto = ventana.getTxtBuscarProducto().getText().trim();
            
            if (nombreProducto.isEmpty()) {
                ManejadorDialogos.mostrarAdvertencia(ventana, 
                    "Ingrese el nombre del producto a buscar");
                ventana.getTxtBuscarProducto().requestFocus();
                return;
            }
            
            // Buscar producto
            Producto producto = null;
            for (Producto p : inventario.getProductos()) {
                if (p.getNombre().toLowerCase().contains(nombreProducto.toLowerCase())) {
                    producto = p;
                    break;
                }
            }
            
            if (producto == null) {
                ManejadorDialogos.mostrarError(ventana, 
                    "No se encontró ningún producto con ese nombre");
                return;
            }
            
            // Obtener cantidad
            int cantidad = (Integer) ventana.getSpinnerCantidad().getValue();
            
            if (cantidad <= 0) {
                ManejadorDialogos.mostrarError(ventana, 
                    "La cantidad debe ser mayor a 0");
                return;
            }
            
            // Validar stock disponible
            if (cantidad > producto.getStock()) {
                ManejadorDialogos.mostrarError(ventana, 
                    "Stock insuficiente.\nDisponible: " + producto.getStock() + " unidades");
                return;
            }
            
            // Verificar si el producto ya está en el carrito
            ItemVenta itemExistente = null;
            for (ItemVenta item : itemsVenta) {
                if (item.getProducto().getId() == producto.getId()) {
                    itemExistente = item;
                    break;
                }
            }
            
            if (itemExistente != null) {
                // Actualizar cantidad si ya existe
                int nuevaCantidad = itemExistente.getCantidad() + cantidad;
                if (nuevaCantidad > producto.getStock()) {
                    ManejadorDialogos.mostrarError(ventana, 
                        "Stock insuficiente para la cantidad total");
                    return;
                }
                itemExistente.setCantidad(nuevaCantidad);
            } else {
                // Crear nuevo item
                ItemVenta nuevoItem = new ItemVenta(producto, cantidad);
                itemsVenta.add(nuevoItem);
            }
            
            // Actualizar tabla
            actualizarTablaCarrito();
            calcularTotales();
            
            // Limpiar búsqueda
            ventana.getTxtBuscarProducto().setText("");
            ventana.getSpinnerCantidad().setValue(1);
            ventana.getTxtBuscarProducto().requestFocus();
            
        } catch (Exception e) {
            ManejadorDialogos.mostrarError(ventana, 
                "Error al agregar producto: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Actualiza la tabla del carrito
     */
    private void actualizarTablaCarrito() {
        modeloCarrito.setRowCount(0);
        
        for (ItemVenta item : itemsVenta) {
            Object[] fila = {
                item.getProducto().getNombre(),
                item.getCantidad(),
                String.format("$%.2f", item.getProducto().getPrecio()),
                String.format("$%.2f", item.getSubtotal())
            };
            modeloCarrito.addRow(fila);
        }
    }
    
    /**
     * Quita un item del carrito
     */
    public void quitarDelCarrito() {
        int filaSeleccionada = ventana.getTablaCarrito().getSelectedRow();
        
        if (filaSeleccionada >= 0) {
            ItemVenta item = itemsVenta.get(filaSeleccionada);
            
            boolean confirmado = ManejadorDialogos.confirmar(ventana,
                "¿Quitar " + item.getProducto().getNombre() + " del carrito?");
            
            if (confirmado) {
                itemsVenta.remove(filaSeleccionada);
                actualizarTablaCarrito();
                calcularTotales();
            }
        } else {
            ManejadorDialogos.mostrarAdvertencia(ventana, 
                "Seleccione un item del carrito para quitar");
        }
    }
    
    /**
     * Calcula los totales de la venta
     */
    private void calcularTotales() {
        double subtotal = 0;
        
        for (ItemVenta item : itemsVenta) {
            subtotal += item.getSubtotal();
        }
        
        double iva = subtotal * 0.16; // 16% de IVA
        double total = subtotal + iva;
        
        // Actualizar labels
        ventana.getLblSubtotal().setText(String.format("$%.2f", subtotal));
        ventana.getLblIVA().setText(String.format("$%.2f", iva));
        ventana.getLblTotal().setText(String.format("$%.2f", total));
    }
    
    /**
     * Procesa la venta completa
     */
    public void procesarVenta() {
        try {
            // Validar que hay items
            if (itemsVenta.isEmpty()) {
                ManejadorDialogos.mostrarAdvertencia(ventana, 
                    "El carrito está vacío.\nAgregue productos para realizar la venta.");
                return;
            }
            
            // Validar que hay cliente seleccionado
            Cliente cliente = (Cliente) ventana.getComboClientes().getSelectedItem();
            if (cliente == null) {
                ManejadorDialogos.mostrarAdvertencia(ventana, 
                    "Debe seleccionar un cliente");
                ventana.getComboClientes().requestFocus();
                return;
            }
            
            // Calcular total
            double total = 0;
            for (ItemVenta item : itemsVenta) {
                total += item.getSubtotal();
            }
            total = total * 1.16; // Con IVA
            
            // Confirmar venta
            String mensaje = String.format(
                "¿Confirmar venta?\n\n" +
                "Cliente: %s\n" +
                "Items: %d\n" +
                "Total: $%.2f",
                cliente.getNombre(),
                itemsVenta.size(),
                total
            );
            
            boolean confirmado = ManejadorDialogos.confirmar(ventana, mensaje);
            
            if (!confirmado) {
                return;
            }
            
            // Crear venta
            Venta venta = new Venta(cliente, new ArrayList<>(itemsVenta));
            
            // Registrar venta (esto actualiza el stock automáticamente)
            if (inventario.registrarVenta(venta)) {
                ManejadorDialogos.mostrarExito(ventana,
                    "¡Venta procesada exitosamente!\n\n" +
                    "ID Venta: " + venta.getId() + "\n" +
                    "Total: $" + String.format("%.2f", venta.getTotal()));
                
                // Limpiar carrito
                limpiarCarrito();
                
                System.out.println("✓ Venta procesada: ID=" + venta.getId() + 
                                 ", Total=$" + String.format("%.2f", venta.getTotal()));
            } else {
                ManejadorDialogos.mostrarError(ventana, 
                    "No se pudo procesar la venta");
            }
            
        } catch (Exception e) {
            ManejadorDialogos.mostrarError(ventana, 
                "Error al procesar venta: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Limpia el carrito
     */
    private void limpiarCarrito() {
        boolean confirmado = true;
        
        if (!itemsVenta.isEmpty()) {
            confirmado = ManejadorDialogos.confirmar(ventana,
                "¿Está seguro de limpiar el carrito?");
        }
        
        if (confirmado) {
            itemsVenta.clear();
            actualizarTablaCarrito();
            calcularTotales();
            ventana.getTxtBuscarProducto().setText("");
            ventana.getSpinnerCantidad().setValue(1);
            ventana.getComboClientes().setSelectedIndex(0);
        }
    }
    
    /**
     * Configura todos los eventos
     */
    private void configurarEventos() {
        // Botón agregar al carrito
        ventana.getBtnAgregarCarrito().addActionListener(e -> agregarAlCarrito());
        
        // Botón quitar del carrito
        ventana.getBtnQuitarItem().addActionListener(e -> quitarDelCarrito());
        
        // Botón procesar venta
        ventana.getBtnProcesarVenta().addActionListener(e -> procesarVenta());
        
        // Botón limpiar carrito
        ventana.getBtnLimpiarCarrito().addActionListener(e -> limpiarCarrito());
        
        // Enter en búsqueda
        ventana.getTxtBuscarProducto().addActionListener(e -> agregarAlCarrito());
        
        // Autocompletado de productos (opcional)
        ventana.getTxtBuscarProducto().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                // Aquí podrías agregar sugerencias de productos
            }
        });
    }
}
