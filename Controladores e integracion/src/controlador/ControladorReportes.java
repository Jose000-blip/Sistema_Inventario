package controlador;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.*;
import modelo.*;
import vista.VentanaReportes;
import utilidades.*;

/**
 * Controlador de la ventana de reportes
 * Genera diferentes tipos de reportes del sistema
 * @author Dairo Narvaez
 */
public class ControladorReportes {

    private VentanaReportes ventana;
    private Inventario inventario;
    private DefaultTableModel modeloTabla;

    public ControladorReportes(VentanaReportes ventana) {
        this.ventana = ventana;
        this.inventario = Inventario.getInstance();
        inicializar();
    }

    /**
     * Inicializa el controlador
     */
    private void inicializar() {
        configurarTabla();
        cargarTiposReporte();
        configurarEventos();
        System.out.println("ControladorReportes inicializado");
    }

    /**
     * Configura la tabla de resultados
     */
    private void configurarTabla() {
        modeloTabla = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ventana.getTablaReporte().setModel(modeloTabla);
        ConfiguradorTablas.configurarTabla(ventana.getTablaReporte());
    }

    /**
     * Carga los tipos de reporte en el ComboBox
     */
    private void cargarTiposReporte() {
        String[] tipos = {
            "Seleccione un reporte",
            "Productos más vendidos",
            "Ventas por período",
            "Productos con stock bajo",
            "Estadísticas generales",
            "Lista completa de productos",
            "Lista completa de clientes",
            "Historial de ventas"
        };

        DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>(tipos);
        ventana.getComboTipoReporte().setModel(modelo);
    }

    /**
     * Genera el reporte seleccionado
     */
    public void generarReporte() {
        String tipoReporte = (String) ventana.getComboTipoReporte().getSelectedItem();

        if (tipoReporte == null || tipoReporte.equals("Seleccione un reporte")) {
            ManejadorDialogos.mostrarAdvertencia(ventana,
                    "Debe seleccionar un tipo de reporte");
            return;
        }

        try {
            switch (tipoReporte) {
                case "Productos más vendidos":
                    reporteProductosMasVendidos();
                    break;
                case "Ventas por período":
                    reporteVentasPorPeriodo();
                    break;
                case "Productos con stock bajo":
                    reporteStockBajo();
                    break;
                case "Estadísticas generales":
                    reporteEstadisticas();
                    break;
                case "Lista completa de productos":
                    reporteListaProductos();
                    break;
                case "Lista completa de clientes":
                    reporteListaClientes();
                    break;
                case "Historial de ventas":
                    reporteHistorialVentas();
                    break;
            }
        } catch (Exception e) {
            ManejadorDialogos.mostrarError(ventana,
                    "Error al generar reporte: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Reporte de productos más vendidos
     */
    private void reporteProductosMasVendidos() {
        String[] columnas = {"Posición", "Producto", "Cantidad Vendida", "Total Generado"};
        modeloTabla.setColumnIdentifiers(columnas);
        modeloTabla.setRowCount(0);

        Map<Producto, Integer> ventasPorProducto = new HashMap<>();

        for (Venta venta : inventario.getVentas()) {
            for (ItemVenta item : venta.getItems()) {
                Producto p = item.getProducto();
                int cantidad = item.getCantidad();
                ventasPorProducto.put(p, ventasPorProducto.getOrDefault(p, 0) + cantidad);
            }
        }

        List<Map.Entry<Producto, Integer>> lista = new ArrayList<>(ventasPorProducto.entrySet());
        lista.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        int posicion = 1;
        for (Map.Entry<Producto, Integer> entry : lista) {
            if (posicion > 10) break; // Top 10

            Producto p = entry.getKey();
            int cantidadVendida = entry.getValue();
            double totalGenerado = p.getPrecio() * cantidadVendida;

            Object[] fila = {
                    posicion++,
                    p.getNombre(),
                    cantidadVendida,
                    String.format("$%.2f", totalGenerado)
            };
            modeloTabla.addRow(fila);
        }

        if (lista.isEmpty()) {
            ManejadorDialogos.mostrarAdvertencia(ventana,
                    "No hay datos de ventas para mostrar");
        }
    }

    /**
     * Reporte de ventas por período
     */
    private void reporteVentasPorPeriodo() {
        String[] columnas = {"ID Venta", "Fecha", "Cliente", "Items", "Total"};
        modeloTabla.setColumnIdentifiers(columnas);
        modeloTabla.setRowCount(0);

        double totalGeneral = 0;

        for (Venta venta : inventario.getVentas()) {
            Object[] fila = {
                    venta.getId(),
                    venta.getFecha().toString(),
                    venta.getCliente().getNombre(),
                    venta.getItems().size(),
                    String.format("$%.2f", venta.getTotal())
            };
            modeloTabla.addRow(fila);
            totalGeneral += venta.getTotal();
        }

        // Agregar fila de total
        Object[] filaTotal = {
                "",
                "",
                "",
                "TOTAL:",
                String.format("$%.2f", totalGeneral)
        };
        modeloTabla.addRow(filaTotal);
    }

    /**
     * Reporte de productos con stock bajo
     */
    private void reporteStockBajo() {
        String[] columnas = {"ID", "Producto", "Stock Actual", "Categoría", "Estado"};
        modeloTabla.setColumnIdentifiers(columnas);
        modeloTabla.setRowCount(0);

        int stockMinimo = 10; // Umbral de stock bajo

        for (Producto p : inventario.getProductos()) {
            if (p.getStock() < stockMinimo) {
                String estado;
                if (p.getStock() == 0) {
                    estado = "AGOTADO";
                } else if (p.getStock() < 5) {
                    estado = "CRÍTICO";
                } else {
                    estado = "BAJO";
                }

                Object[] fila = {
                        p.getId(),
                        p.getNombre(),
                        p.getStock(),
                        p.getCategoria().getNombre(),
                        estado
                };
                modeloTabla.addRow(fila);
            }
        }

        if (modeloTabla.getRowCount() == 0) {
            ManejadorDialogos.mostrarExito(ventana,
                    "¡Excelente! Todos los productos tienen stock suficiente");
        }
    }

    /**
     * Reporte de estadísticas generales
     */
    private void reporteEstadisticas() {
        String[] columnas = {"Estadística", "Valor"};
        modeloTabla.setColumnIdentifiers(columnas);
        modeloTabla.setRowCount(0);

        // Total de productos
        int totalProductos = inventario.getProductos().size();
        modeloTabla.addRow(new Object[]{"Total de Productos", totalProductos});

        // Total de clientes
        int totalClientes = inventario.getClientes().size();
        modeloTabla.addRow(new Object[]{"Total de Clientes", totalClientes});

        // Total de ventas realizadas
        int totalVentas = inventario.getVentas().size();
        modeloTabla.addRow(new Object[]{"Total de Ventas", totalVentas});

        // Monto total vendido
        double montoTotal = 0;
        for (Venta v : inventario.getVentas()) {
            montoTotal += v.getTotal();
        }
        modeloTabla.addRow(new Object[]{"Monto Total Vendido",
                String.format("$%.2f", montoTotal)});

        // Promedio por venta
        double promedio = totalVentas > 0 ? montoTotal / totalVentas : 0;
        modeloTabla.addRow(new Object[]{"Promedio por Venta",
                String.format("$%.2f", promedio)});

        // Total de categorías
        int totalCategorias = inventario.getCategorias().size();
        modeloTabla.addRow(new Object[]{"Total de Categorías", totalCategorias});

        // Productos con stock bajo
        int stockBajo = (int) inventario.getProductos().stream()
                .filter(p -> p.getStock() < 10)
                .count();
        modeloTabla.addRow(new Object[]{"Productos con Stock Bajo", stockBajo});

        // Valor total del inventario
        double valorInventario = 0;
        for (Producto p : inventario.getProductos()) {
            valorInventario += p.getPrecio() * p.getStock();
        }
        modeloTabla.addRow(new Object[]{"Valor Total del Inventario",
                String.format("$%.2f", valorInventario)});
    }

    /**
     * Reporte de lista completa de productos
     */
    private void reporteListaProductos() {
        String[] columnas = {"ID", "Nombre", "Descripción", "Precio", "Stock", "Categoría"};
        modeloTabla.setColumnIdentifiers(columnas);
        modeloTabla.setRowCount(0);

        for (Producto p : inventario.getProductos()) {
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
    }

    /**
     * Reporte de lista completa de clientes
     */
    private void reporteListaClientes() {
        String[] columnas = {"ID", "Nombre", "Correo", "Teléfono"};
        modeloTabla.setColumnIdentifiers(columnas);
        modeloTabla.setRowCount(0);

        for (Cliente c : inventario.getClientes()) {
            Object[] fila = {
                    c.getId(),
                    c.getNombre(),
                    c.getCorreo(),
                    c.getTelefono()
            };
            modeloTabla.addRow(fila);
        }
    }

    /**
     * Reporte de historial de ventas
     */
    private void reporteHistorialVentas() {
        String[] columnas = {"ID Venta", "Fecha", "Cliente", "Total"};
        modeloTabla.setColumnIdentifiers(columnas);
        modeloTabla.setRowCount(0);

        for (Venta v : inventario.getVentas()) {
            Object[] fila = {
                    v.getId(),
                    v.getFecha().toString(),
                    v.getCliente().getNombre(),
                    String.format("$%.2f", v.getTotal())
            };
            modeloTabla.addRow(fila);
        }
    }

    /**
     * Configura todos los eventos
     */
    private void configurarEventos() {
        // Botón generar reporte
        ventana.getBtnGenerar().addActionListener(e -> generarReporte());
    }
}
