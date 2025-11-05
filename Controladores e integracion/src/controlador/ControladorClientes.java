package controlador;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.util.List;
import modelo.*;
import vista.VentanaClientes;
import utilidades.*;

/**
 * Controlador de la ventana de clientes
 * Maneja el CRUD completo de clientes
 * @author Dairo Narvaez
 */
public class ControladorClientes {
    
    private VentanaClientes ventana;
    private Inventario inventario;
    private DefaultTableModel modeloTabla;
    private Cliente clienteSeleccionado;
    
    public ControladorClientes(VentanaClientes ventana) {
        this.ventana = ventana;
        this.inventario = Inventario.getInstance();
        this.clienteSeleccionado = null;
        inicializar();
    }
    
    /**
     * Inicializa el controlador
     */
    private void inicializar() {
        configurarTabla();
        cargarClientes();
        configurarEventos();
        System.out.println("ControladorClientes inicializado");
    }
    
    /**
     * Configura la tabla de clientes
     */
    private void configurarTabla() {
        String[] columnas = {"ID", "Nombre", "Teléfono", "Email", "Dirección"};
        
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        ventana.getTablaClientes().setModel(modeloTabla);
        ConfiguradorTablas.configurarTabla(ventana.getTablaClientes());
    }
    
    /**
     * Carga todos los clientes en la tabla
     */
    public void cargarClientes() {
        modeloTabla.setRowCount(0);
        
        List<Cliente> clientes = inventario.getClientes();
        
        for (Cliente c : clientes) {
            Object[] fila = {
                c.getId(),
                c.getNombre(),
                c.getTelefono(),
                c.getEmail(),
                c.getDireccion()
            };
            modeloTabla.addRow(fila);
        }
        
        System.out.println("✓ Cargados " + clientes.size() + " clientes");
    }
    
    /**
     * Agrega un nuevo cliente
     */
    public void agregarCliente() {
        try {
            // Obtener datos del formulario
            String nombre = ventana.getTxtNombre().getText().trim();
            String telefono = ventana.getTxtTelefono().getText().trim();
            String email = ventana.getTxtEmail().getText().trim();
            String direccion = ventana.getTxtDireccion().getText().trim();
            
            // Validar campos
            if (!ValidadorFormularios.validarCampoTexto(nombre, "Nombre")) {
                ventana.getTxtNombre().requestFocus();
                return;
            }
            
            if (!ValidadorFormularios.validarCampoTexto(telefono, "Teléfono")) {
                ventana.getTxtTelefono().requestFocus();
                return;
            }
            
            if (!ValidadorFormularios.validarCampoTexto(email, "Email")) {
                ventana.getTxtEmail().requestFocus();
                return;
            }
            
            // Validar formato de email
            if (!ValidadorFormularios.validarEmail(email)) {
                ManejadorDialogos.mostrarError(ventana, 
                    "El formato del email no es válido");
                ventana.getTxtEmail().requestFocus();
                return;
            }
            
            if (!ValidadorFormularios.validarCampoTexto(direccion, "Dirección")) {
                ventana.getTxtDireccion().requestFocus();
                return;
            }
            
            // Crear cliente
            Cliente cliente = new Cliente(nombre, telefono, email, direccion);
            
            // Agregar al inventario
            if (inventario.agregarCliente(cliente)) {
                ManejadorDialogos.mostrarExito(ventana, 
                    "Cliente agregado exitosamente");
                cargarClientes();
                limpiarFormulario();
            } else {
                ManejadorDialogos.mostrarError(ventana, 
                    "No se pudo agregar el cliente");
            }
            
        } catch (Exception e) {
            ManejadorDialogos.mostrarError(ventana, 
                "Error al agregar cliente: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Edita el cliente seleccionado
     */
    public void editarCliente() {
        if (clienteSeleccionado == null) {
            ManejadorDialogos.mostrarAdvertencia(ventana, 
                "Debe seleccionar un cliente de la tabla para editar");
            return;
        }
        
        try {
            // Obtener datos del formulario
            String nombre = ventana.getTxtNombre().getText().trim();
            String telefono = ventana.getTxtTelefono().getText().trim();
            String email = ventana.getTxtEmail().getText().trim();
            String direccion = ventana.getTxtDireccion().getText().trim();
            
            // Validar
            if (!ValidadorFormularios.validarCampoTexto(nombre, "Nombre")) {
                return;
            }
            
            if (!ValidadorFormularios.validarEmail(email)) {
                ManejadorDialogos.mostrarError(ventana, 
                    "El formato del email no es válido");
                return;
            }
            
            // Actualizar cliente
            clienteSeleccionado.setNombre(nombre);
            clienteSeleccionado.setTelefono(telefono);
            clienteSeleccionado.setEmail(email);
            clienteSeleccionado.setDireccion(direccion);
            
            ManejadorDialogos.mostrarExito(ventana, 
                "Cliente actualizado exitosamente");
            cargarClientes();
            limpiarFormulario();
            
        } catch (Exception e) {
            ManejadorDialogos.mostrarError(ventana, 
                "Error al editar cliente: " + e.getMessage());
        }
    }
    
    /**
     * Elimina el cliente seleccionado
     */
    public void eliminarCliente() {
        if (clienteSeleccionado == null) {
            ManejadorDialogos.mostrarAdvertencia(ventana, 
                "Debe seleccionar un cliente de la tabla para eliminar");
            return;
        }
        
        boolean confirmado = ManejadorDialogos.confirmar(ventana,
            "¿Está seguro de eliminar el cliente?\n\n" +
            "Nombre: " + clienteSeleccionado.getNombre() + "\n" +
            "Esta acción no se puede deshacer.");
        
        if (confirmado) {
            if (inventario.eliminarCliente(clienteSeleccionado.getId())) {
                ManejadorDialogos.mostrarExito(ventana, 
                    "Cliente eliminado exitosamente");
                cargarClientes();
                limpiarFormulario();
            } else {
                ManejadorDialogos.mostrarError(ventana, 
                    "No se pudo eliminar el cliente");
            }
        }
    }
    
    /**
     * Busca clientes por nombre
     */
    public void buscarClientes() {
        String termino = ventana.getTxtBuscar().getText().trim();
        
        if (termino.isEmpty()) {
            cargarClientes();
            return;
        }
        
        modeloTabla.setRowCount(0);
        
        List<Cliente> resultados = inventario.buscarClientesPorNombre(termino);
        
        for (Cliente c : resultados) {
            Object[] fila = {
                c.getId(),
                c.getNombre(),
                c.getTelefono(),
                c.getEmail(),
                c.getDireccion()
            };
            modeloTabla.addRow(fila);
        }
        
        System.out.println("✓ Búsqueda: " + resultados.size() + " resultados");
    }
    
    /**
     * Maneja la selección de un cliente en la tabla
     */
    private void seleccionarClienteDeTabla() {
        int filaSeleccionada = ventana.getTablaClientes().getSelectedRow();
        
        if (filaSeleccionada >= 0) {
            int id = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
            clienteSeleccionado = inventario.buscarCliente(id);
            
            if (clienteSeleccionado != null) {
                ventana.getTxtNombre().setText(clienteSeleccionado.getNombre());
                ventana.getTxtTelefono().setText(clienteSeleccionado.getTelefono());
                ventana.getTxtEmail().setText(clienteSeleccionado.getEmail());
                ventana.getTxtDireccion().setText(clienteSeleccionado.getDireccion());
                
                System.out.println("✓ Cliente seleccionado: " + clienteSeleccionado.getNombre());
            }
        }
    }
    
    /**
     * Limpia el formulario
     */
    private void limpiarFormulario() {
        ventana.getTxtNombre().setText("");
        ventana.getTxtTelefono().setText("");
        ventana.getTxtEmail().setText("");
        ventana.getTxtDireccion().setText("");
        ventana.getTxtBuscar().setText("");
        clienteSeleccionado = null;
        ventana.getTablaClientes().clearSelection();
    }
    
    /**
     * Configura todos los eventos
     */
    private void configurarEventos() {
        // Botones principales
        ventana.getBtnAgregar().addActionListener(e -> agregarCliente());
        ventana.getBtnEditar().addActionListener(e -> editarCliente());
        ventana.getBtnEliminar().addActionListener(e -> eliminarCliente());
        ventana.getBtnLimpiar().addActionListener(e -> limpiarFormulario());
        ventana.getBtnBuscar().addActionListener(e -> buscarClientes());
        
        // Selección en tabla
        ventana.getTablaClientes().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarClienteDeTabla();
            }
        });
        
        // Busqueda en tiempo real
        ventana.getTxtBuscar().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                buscarClientes();
            }
        });
    }
}