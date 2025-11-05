package main;

import javax.swing.*;
import java.awt.*;
import modelo.*;
import vista.VentanaPrincipal;
import controlador.ControladorPrincipal;
import utilidades.GestorArchivos;

/**
 * Clase principal que inicia la aplicación
 * @author Dairo Narvaez
 */
public class Main {
    
    public static void main(String[] args) {
        // Configurar apariencia moderna
        configurarLookAndFeel();
        
        // Cargar datos guardados o crear datos de ejemplo
        cargarDatos();
        
        // Iniciar aplicación en el Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                VentanaPrincipal ventana = new VentanaPrincipal();
                ControladorPrincipal controlador = new ControladorPrincipal(ventana);
                
                ventana.setVisible(true);
                
                // Guardar datos al cerrar
                ventana.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        int respuesta = JOptionPane.showConfirmDialog(
                            ventana,
                            "¿Desea guardar los cambios antes de salir?",
                            "Confirmar salida",
                            JOptionPane.YES_NO_CANCEL_OPTION,
                            JOptionPane.QUESTION_MESSAGE
                        );
                        
                        if (respuesta == JOptionPane.YES_OPTION) {
                            guardarDatos();
                            System.exit(0);
                        } else if (respuesta == JOptionPane.NO_OPTION) {
                            System.exit(0);
                        }
                        // Si es CANCEL, no hacer nada (no cerrar)
                    }
                });
                
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                    "Error al iniciar la aplicación: " + e.getMessage(),
                    "Error Fatal",
                    JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
    
    /**
     * Configura el Look and Feel de la aplicación
     */
    private static void configurarLookAndFeel() {
        try {
            // Usar Nimbus para apariencia moderna
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            
            // Personalizar colores globales
            UIManager.put("control", new Color(240, 240, 240));
            UIManager.put("nimbusBase", new Color(102, 126, 234));
            UIManager.put("nimbusBlueGrey", new Color(50, 50, 50));
            UIManager.put("nimbusLightBackground", Color.WHITE);
            
            // Fuentes
            Font fuenteGlobal = new Font("Segoe UI", Font.PLAIN, 12);
            UIManager.put("Button.font", fuenteGlobal);
            UIManager.put("Label.font", fuenteGlobal);
            UIManager.put("TextField.font", fuenteGlobal);
            UIManager.put("Table.font", fuenteGlobal);
            
            System.out.println("Look and Feel configurado: Nimbus");
            
        } catch (Exception e) {
            System.err.println("No se pudo configurar Look and Feel Nimbus");
            try {
                // Fallback al Look and Feel del sistema
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                System.out.println("Usando Look and Feel del sistema");
            } catch (Exception ex) {
                System.err.println("Error configurando Look and Feel: " + ex.getMessage());
            }
        }
    }
    
    /**
     * Carga los datos guardados o crea datos de ejemplo
     */
    private static void cargarDatos() {
        try {
            // Intentar cargar datos guardados (si Persona 1 implementó GestorArchivos)
            GestorArchivos.cargarTodosLosDatos();
            System.out.println("✓ Datos cargados desde archivos");
            
            // Si no hay datos, cargar ejemplos
            if (Inventario.getInstance().getProductos().isEmpty()) {
                System.out.println("No hay datos guardados, cargando datos de ejemplo...");
                cargarDatosEjemplo();
            }
            
        } catch (Exception e) {
            System.err.println("Error al cargar datos: " + e.getMessage());
            System.out.println("Cargando datos de ejemplo...");
            cargarDatosEjemplo();
        }
    }
    
    /**
     * Crea datos de ejemplo para testing
     */
    private static void cargarDatosEjemplo() {
        Inventario inv = Inventario.getInstance();
        
        try {
            // Crear categorías
            Categoria electronica = new Categoria("Electrónica", "Dispositivos electrónicos y accesorios");
            Categoria alimentos = new Categoria("Alimentos", "Productos alimenticios");
            Categoria hogar = new Categoria("Hogar", "Artículos para el hogar");
            
            inv.agregarCategoria(electronica);
            inv.agregarCategoria(alimentos);
            inv.agregarCategoria(hogar);
            
            // Crear productos
            inv.agregarProducto(new Producto(
                "Laptop HP Pavilion 15",
                "Laptop HP 15.6\", Intel i5, 8GB RAM, 256GB SSD",
                15999.99,
                10,
                electronica
            ));
            
            inv.agregarProducto(new Producto(
                "Mouse Logitech M185",
                "Mouse inalámbrico con receptor USB",
                299.99,
                50,
                electronica
            ));
            
            inv.agregarProducto(new Producto(
                "Teclado Mecánico RGB",
                "Teclado mecánico retroiluminado RGB",
                899.00,
                25,
                electronica
            ));
            
            inv.agregarProducto(new Producto(
                "Monitor Samsung 24\"",
                "Monitor Full HD 24 pulgadas",
                2499.00,
                15,
                electronica
            ));
            
            inv.agregarProducto(new Producto(
                "Arroz Premium 1kg",
                "Arroz blanco de grano largo",
                25.50,
                100,
                alimentos
            ));
            
            inv.agregarProducto(new Producto(
                "Aceite de Oliva 1L",
                "Aceite de oliva extra virgen",
                89.90,
                40,
                alimentos
            ));
            
            inv.agregarProducto(new Producto(
                "Café Molido 500g",
                "Café premium molido",
                120.00,
                60,
                alimentos
            ));
            
            inv.agregarProducto(new Producto(
                "Lámpara LED",
                "Lámpara de escritorio LED regulable",
                349.00,
                30,
                hogar
            ));
            
            inv.agregarProducto(new Producto(
                "Juego de Toallas",
                "Set de 3 toallas de algodón",
                199.00,
                20,
                hogar
            ));
            
            // Crear clientes
            inv.agregarCliente(new Cliente(
                "Juan Pérez García",
                "555-1234",
                "juan.perez@email.com",
                "Calle Principal 123, Col. Centro"
            ));
            
            inv.agregarCliente(new Cliente(
                "María González López",
                "555-5678",
                "maria.gonzalez@email.com",
                "Av. Reforma 456, Col. Juárez"
            ));
            
            inv.agregarCliente(new Cliente(
                "Carlos Rodríguez Sánchez",
                "555-9012",
                "carlos.rodriguez@email.com",
                "Calle Morelos 789, Col. Del Valle"
            ));
            
            inv.agregarCliente(new Cliente(
                "Ana Martínez Flores",
                "555-3456",
                "ana.martinez@email.com",
                "Av. Universidad 321, Col. Narvarte"
            ));
            
            System.out.println("✓ Datos de ejemplo cargados exitosamente");
            System.out.println("  - " + inv.getCategorias().size() + " categorías");
            System.out.println("  - " + inv.getProductos().size() + " productos");
            System.out.println("  - " + inv.getClientes().size() + " clientes");
            
        } catch (Exception e) {
            System.err.println("Error al crear datos de ejemplo: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Guarda todos los datos
     */
    private static void guardarDatos() {
        try {
            GestorArchivos.guardarTodosLosDatos();
            System.out.println("✓ Datos guardados exitosamente");
        } catch (Exception e) {
            System.err.println("Error al guardar datos: " + e.getMessage());
            JOptionPane.showMessageDialog(null,
                "Error al guardar los datos: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}