package controlador;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.util.List;
import modelo.*;
import vista.VentanaProductos;
import utilidades.*;

/**
 * Controlador de la ventana de productos
 * Maneja el CRUD completo de productos
 * @author Dairo Narvaez
 */
public class ControladorProductos {
    
    private VentanaProductos ventana;
    private Inventario inventario;
    private DefaultTableModel modeloTabla;
    private Producto productoSeleccionado;
    
    public ControladorProductos(VentanaProductos ventana) {
        this.ventana = ventana;
        this.inventario = Inventario.getInstance();
        this.productoSeleccionado = null;
        inicializar();
    }
    
    /**
     * Inicializa el controlador
     */
    private void inicializar() {
        configurarTabla();
        cargarCategorias();
        cargarProductos();
        configurarEventos();
        System.out.println("ControladorProductos inicializado");
    }
    
    /**
     * Configura la tabla de productos
     */
    private void configurarTabla() {
        String[] columnas = {"ID", "Nombre", "Descripción", "Precio", "Stock", "Categoría"};
        
        // Crear modelo de tabla no editable
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        ventana.getTablaProductos().setModel(modeloTabla);
        
        // Configurar apariencia de la tabla
        ConfiguradorTablas.configurarTabla(ventana.getTablaProductos());
    }
    
    /**
     * Carga todos los productos en la tabla
     */
    public void cargarProductos() {
        modeloTabla.setRowCount(0); // Limpiar tabla
        
        List<Producto> productos = inventario.getProductos();
        
        for (Producto p : productos) {
            Object[] fila = {
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                String.format("$%.2f", p.getPrecio()),
                p.getStock(),
                p.getCategoria().getNombre()
            };
            modeloTabla.addRow(fila);
        }
        
        System.out.println("✓ Cargados " + productos.size() + " productos");
    }
    
    /**
     * Carga las categorías en el ComboBox
     */
    private void cargarCategorias() {
        DefaultComboBoxModel<Categoria> modelo = new DefaultComboBoxModel<>();
        
        for (Categoria cat : inventario.getCategorias()) {
            modelo.addElement(cat);
        }
        
        ventana.getComboCategorias().setModel(modelo);
    }
    
    /**
     * Agrega un nuevo producto
     */
    public void agregarProducto() {
        try {
            // Obtener datos del formulario
            String nombre = ventana.getTxtNombre().getText().trim();
            String descripcion = ventana.getTxtDescripcion().getText().trim();
            String precioTexto = ventana.getTxtPrecio().getText().trim();
            int stock = (Integer) ventana.getSpinnerStock().getValue();
            Categoria categoria = (Categoria) ventana.getComboCategorias().getSelectedItem();
            
            // Validar campos vacíos
            if (!ValidadorFormularios.validarCampoTexto(nombre, "Nombre")) {
                ventana.getTxtNombre().requestFocus();
                return;
            }
            
            if (!ValidadorFormularios.validarCampoTexto(descripcion, "Descripción")) {
                ventana.getTxtDescripcion().requestFocus();
                return;
            }
            
            if (!ValidadorFormularios.validarCampoTexto(precioTexto, "Precio")) {
                ventana.getTxtPrecio().requestFocus();
                return;
            }
            
            // Validar precio
            double precio;
            try {
                precio = Double.parseDouble(precioTexto);
                if (precio <= 0) {
                    ManejadorDialogos.mostrarError(ventana, "El precio debe ser mayor a 0");
                    ventana.getTxtPrecio().requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                ManejadorDialogos.mostrarError(ventana, "El precio debe ser un número válido");
                ventana.getTxtPrecio().requestFocus();
                return;
            }
            
            // Validar stock
            if (stock < 0) {
                ManejadorDialogos.mostrarError(ventana, "El stock no puede ser negativo");
                return;
            }
            
            // Validar categoría
            if (categoria == null) {
                ManejadorDialogos.mostrarError(ventana, "Debe seleccionar una categoría");
                return;
            }
            
            // Crear producto
            Producto producto = new Producto(nombre, descripcion, precio, stock, categoria);
            
            // Agregar al inventario
            if (inventario.agregarProducto(producto)) {
                ManejadorDialogos.mostrarExito(ventana, "Producto agregado exitosamente");
                cargarProductos();
                limpiarFormulario();
            } else {
                ManejadorDialogos.mostrarError(ventana, "No se pudo agregar el producto");
            }
            
        } catch (Exception e) {
            ManejadorDialogos.mostrarError(ventana, "Error al agregar producto: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Edita el producto seleccionado
     */
    public void editarProducto() {
        if (productoSeleccionado == null) {
            ManejadorDialogos.mostrarAdvertencia(ventana, 
                "Debe seleccionar un producto de la tabla para editar");
            return;
        }
        
        try {
            // Obtener datos del formulario
            String nombre = ventana.getTxtNombre().getText().trim();
            String descripcion = ventana.getTxtDescripcion().getText().trim();
            String precioTexto = ventana.getTxtPrecio().getText().trim();
            int stock = (Integer) ventana.getSpinnerStock().getValue();
            Categoria categoria = (Categoria) ventana.getComboCategorias().getSelectedItem();
            
            // Validar
            if (!ValidadorFormularios.validarCampoTexto(nombre, "Nombre")) {
                return;
            }
            
            double precio = Double.parseDouble(precioTexto);
            if (precio <= 0) {
                ManejadorDialogos.mostrarError(ventana, "El precio debe ser mayor a 0");
                return;
            }
            
            // Actualizar producto
            productoSeleccionado.setNombre(nombre);
            productoSeleccionado.setDescripcion(descripcion);
            productoSeleccionado.setPrecio(precio);
            productoSeleccionado.setStock(stock);
            productoSeleccionado.setCategoria(categoria);
            
            ManejadorDialogos.mostrarExito(ventana, "Producto actualizado exitosamente");
            cargarProductos();
            limpiarFormulario();
            
        } catch (NumberFormatException e) {
            ManejadorDialogos.mostrarError(ventana, "El precio debe ser un número válido");
        } catch (Exception e) {
            ManejadorDialogos.mostrarError(ventana, "Error al editar producto: " + e.getMessage());
        }
    }
    
    /**
     * Elimina el producto seleccionado
     */
    public void eliminarProducto() {
        if (productoSeleccionado == null) {
            ManejadorDialogos.mostrarAdvertencia(ventana, 
                "Debe seleccionar un producto de la tabla para eliminar");
            return;
        }
        
        boolean confirmado = ManejadorDialogos.confirmar(ventana,
            "¿Está seguro de eliminar el producto?\n\n" +
            "Nombre: " + productoSeleccionado.getNombre() + "\n" +
            "Esta acción no se puede deshacer.");
        
        if (confirmado) {
            if (inventario.eliminarProducto(productoSeleccionado.getId())) {
                ManejadorDialogos.mostrarExito(ventana, "Producto eliminado exitosamente");
                cargarProductos();
                limpiarFormulario();
            } else {
                ManejadorDialogos.mostrarError(ventana, "No se pudo eliminar el producto");
            }
        }
    }
    
    /**
     * Busca productos por nombre
     */
    public void buscarProductos() {
        String termino = ventana.getTxtBuscar().getText().trim();
        
        if (termino.isEmpty()) {
            cargarProductos();
            return;
        }
        
        modeloTabla.setRowCount(0);
        
        List<Producto> resultados = inventario.buscarProductosPorNombre(termino);
        
        for (Producto p : resultados) {
            Object[] fila = {
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                String.format("$%.2f", p.getPrecio()),
                p.getStock(),
                p.getCategoria().getNombre()
            };
            modeloTabla.addRow(fila);
        }
        
        System.out.println("✓ Búsqueda: " + resultados.size() + " resultados para '" + termino + "'");
    }
    
    /**
     * Maneja la selección de un producto en la tabla
     */
    private void seleccionarProductoDeTabla() {
        int filaSeleccionada = ventana.getTablaProductos().getSelectedRow();
        
        if (filaSeleccionada >= 0) {
            int id = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
            productoSeleccionado = inventario.buscarProducto(id);
            
            if (productoSeleccionado != null) {
                // Llenar formulario con datos del producto
                ventana.getTxtNombre().setText(productoSeleccionado.getNombre());
                ventana.getTxtDescripcion().setText(productoSeleccionado.getDescripcion());
                ventana.getTxtPrecio().setText(String.valueOf(productoSeleccionado.getPrecio()));
                ventana.getSpinnerStock().setValue(productoSeleccionado.getStock());
                
                // Seleccionar categoría en combo
                for (int i = 0; i < ventana.getComboCategorias().getItemCount(); i++) {
                    Categoria cat = ventana.getComboCategorias().getItemAt(i);
                    if (cat.getId() == productoSeleccionado.getCategoria().getId()) {
                        ventana.getComboCategorias().setSelectedIndex(i);
                        break;
                    }
                }
                
                System.out.println("✓ Producto seleccionado: " + productoSeleccionado.getNombre());
            }
        }
    }
    
    /**
     * Limpia el formulario
     */
    private void limpiarFormulario() {
        ventana.getTxtNombre().setText("");
        ventana.getTxtDescripcion().setText("");
        ventana.getTxtPrecio().setText("");
        ventana.getSpinnerStock().setValue(0);
        ventana.getComboCategorias().setSelectedIndex(0);
        ventana.getTxtBuscar().setText("");
        productoSeleccionado = null;
        ventana.getTablaProductos().clearSelection();
    }
    
    /**
     * Configura todos los eventos
     */
    private void configurarEventos() {
        // Botones principales
        ventana.getBtnAgregar().addActionListener(e -> agregarProducto());
        ventana.getBtnEditar().addActionListener(e -> editarProducto());
        ventana.getBtnEliminar().addActionListener(e -> eliminarProducto());
        ventana.getBtnLimpiar().addActionListener(e -> limpiarFormulario());
        ventana.getBtnBuscar().addActionListener(e -> buscarProductos());
        
        // Selección en tabla
        ventana.getTablaProductos().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarProductoDeTabla();
            }
        });
        
        // Búsqueda en tiempo real
        ventana.getTxtBuscar().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                buscarProductos();
            }
        });
        
        // Enter en campos de texto
        ventana.getTxtNombre().addActionListener(e -> ventana.getTxtDescripcion().requestFocus());
        ventana.getTxtPrecio().addActionListener(e -> ventana.getSpinnerStock().requestFocus());
    }
}