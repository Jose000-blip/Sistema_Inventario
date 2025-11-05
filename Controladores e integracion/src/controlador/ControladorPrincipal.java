package controlador;

import javax.swing.*;
import modelo.Inventario;
import vista.*;

/**
 * Controlador de la ventana principal
 * Maneja la navegación entre ventanas y estadísticas del dashboard
 * @author Dairo Narvaez
 */
public class ControladorPrincipal {
    
    private VentanaPrincipal ventana;
    private Inventario inventario;
    
    // Referencias a ventanas abiertas
    private VentanaProductos ventanaProductos;
    private VentanaVentas ventanaVentas;
    private VentanaClientes ventanaClientes;
    private VentanaReportes ventanaReportes;
    
    public ControladorPrincipal(VentanaPrincipal ventana) {
        this.ventana = ventana;
        this.inventario = Inventario.getInstance();
        inicializar();
    }
    
    /**
     * Inicializa el controlador
     */
    private void inicializar() {
        cargarEstadisticas();
        configurarEventos();
        System.out.println("ControladorPrincipal inicializado");
    }
    
    /**
     * Carga las estadísticas en el dashboard
     */
    public void cargarEstadisticas() {
        try {
            int totalProductos = inventario.getProductos().size();
            int totalClientes = inventario.getClientes().size();
            int totalVentas = inventario.getVentas().size();
            
            // Calcular total de ventas en dinero
            double totalDinero = 0;
            for (var venta : inventario.getVentas()) {
                totalDinero += venta.getTotal();
            }
            
            // Productos con stock bajo (menos de 10)
            int stockBajo = (int) inventario.getProductos().stream()
                .filter(p -> p.getStock() < 10)
                .count();
            
            // Actualizar labels en la ventana (Persona 2 debe tener estos métodos)
            ventana.actualizarEstadisticas(totalProductos, totalClientes, totalVentas, totalDinero, stockBajo);
            
        } catch (Exception e) {
            System.err.println("Error al cargar estadísticas: " + e.getMessage());
        }
    }
    
    /**
     * Configura los eventos de los botones del menú
     */
    private void configurarEventos() {
        // Botón o menú Productos
        ventana.getBtnProductos().addActionListener(e -> abrirVentanaProductos());
        
        // Botón o menú Ventas
        ventana.getBtnVentas().addActionListener(e -> abrirVentanaVentas());
        
        // Botón o menú Clientes
        ventana.getBtnClientes().addActionListener(e -> abrirVentanaClientes());
        
        // Botón o menú Reportes
        ventana.getBtnReportes().addActionListener(e -> abrirVentanaReportes());
        
        // Botón Actualizar estadísticas
        if (ventana.getBtnActualizar() != null) {
            ventana.getBtnActualizar().addActionListener(e -> cargarEstadisticas());
        }
    }
    
    
    //Abre la ventana de gestión de productos
     
    public void abrirVentanaProductos() {
        if (ventanaProductos == null || !ventanaProductos.isVisible()) {
            ventanaProductos = new VentanaProductos();
            new ControladorProductos(ventanaProductos);
            ventanaProductos.setVisible(true);
        } else {
            ventanaProductos.toFront();
            ventanaProductos.requestFocus();
        }
    }
    
    /**
     * Abre la ventana de ventas
     */
    public void abrirVentanaVentas() {
        if (ventanaVentas == null || !ventanaVentas.isVisible()) {
            ventanaVentas = new VentanaVentas();
            new ControladorVentas(ventanaVentas);
            ventanaVentas.setVisible(true);
        } else {
            ventanaVentas.toFront();
            ventanaVentas.requestFocus();
        }
    }
    
    /**
     * Abre la ventana de gestión de clientes
     */
    public void abrirVentanaClientes() {
        if (ventanaClientes == null || !ventanaClientes.isVisible()) {
            ventanaClientes = new VentanaClientes();
            new ControladorClientes(ventanaClientes);
            ventanaClientes.setVisible(true);
        } else {
            ventanaClientes.toFront();
            ventanaClientes.requestFocus();
        }
    }
    
    /**
     * Abre la ventana de reportes
     */
    public void abrirVentanaReportes() {
        if (ventanaReportes == null || !ventanaReportes.isVisible()) {
            ventanaReportes = new VentanaReportes();
            new ControladorReportes(ventanaReportes);
            ventanaReportes.setVisible(true);
        } else {
            ventanaReportes.toFront();
            ventanaReportes.requestFocus();
        }
    }
}