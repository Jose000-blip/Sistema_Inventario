package com.example.controlador;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;

import com.example.modelo.Cliente;
import com.example.modelo.Inventario;
import com.example.modelo.ItemVenta;
import com.example.modelo.Producto;
import com.example.modelo.Venta;
import com.example.vista.PanelReportes;

public class ControladorReportes {
    private PanelReportes vista;
    private Inventario inventario;

    public ControladorReportes(PanelReportes vista) {
        this.vista = vista;
        this.inventario = Inventario.getInstance();
        inicializar();
    }

    private void inicializar() {
        configurarEventos();
        System.out.println("✓ ControladorReportes inicializado");
    }

    public void generarReporte() {
        String tipoReporte = (String) vista.getCmbTipoReporte().getSelectedItem();

        if (tipoReporte == null || tipoReporte.equals("Seleccione un reporte")) {
            JOptionPane.showMessageDialog(vista, "Selecciona un tipo de reporte", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            switch (tipoReporte) {
                case "Productos más vendidos":
                    reporteProductosMasVendidos();
                    break;
                case "Historial de ventas":
                    reporteHistorialVentas();
                    break;
                case "Productos con stock bajo":
                    reporteStockBajo();
                    break;
                case "Estadísticas generales":
                    reporteEstadisticas();
                    break;
                case "Lista de productos":
                    reporteListaProductos();
                    break;
                case "Lista de clientes":
                    reporteListaClientes();
                    break;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(vista, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reporteProductosMasVendidos() {
        vista.getModeloReporte().setColumnIdentifiers(new Object[]{"Posición", "Producto", "Cantidad", "Total"});
        vista.getModeloReporte().setRowCount(0);

        Map<Producto, Integer> ventasPorProducto = new HashMap<>();
        
        for (Venta venta : inventario.getVentas()) {
            for (ItemVenta item : venta.getItems()) {
                Producto p = item.getProducto();
                int cant = item.getCantidad();
                ventasPorProducto.put(p, ventasPorProducto.getOrDefault(p, 0) + cant);
            }
        }

        List<Map.Entry<Producto, Integer>> lista = new ArrayList<>(ventasPorProducto.entrySet());
        lista.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        int posicion = 1;
        for (Map.Entry<Producto, Integer> entry : lista) {
            if (posicion > 10) break;

            Producto p = entry.getKey();
            int cantidad = entry.getValue();
            double total = p.getPrecio() * cantidad;

            vista.getModeloReporte().addRow(new Object[]{
                posicion++,
                p.getNombre(),
                cantidad,
                String.format("$%.2f", total)
            });
        }
    }

    private void reporteHistorialVentas() {
        vista.getModeloReporte().setColumnIdentifiers(new Object[]{"ID", "Cliente", "Fecha", "Total"});
        vista.getModeloReporte().setRowCount(0);

        for (Venta v : inventario.getVentas()) {
            vista.getModeloReporte().addRow(new Object[]{
                v.getId(),
                v.getCliente().getNombre(),
                v.getFecha().toLocalDate(),
                String.format("$%.2f", v.getTotal())
            });
        }
    }

    private void reporteStockBajo() {
        vista.getModeloReporte().setColumnIdentifiers(new Object[]{"ID", "Producto", "Stock", "Categoría", "Estado"});
        vista.getModeloReporte().setRowCount(0);

        for (Producto p : inventario.getProductos()) {
            if (p.getStock() < 10) {
                String estado = p.getStock() == 0 ? "AGOTADO" : p.getStock() < 5 ? "CRÍTICO" : "BAJO";
                vista.getModeloReporte().addRow(new Object[]{
                    p.getId(),
                    p.getNombre(),
                    p.getStock(),
                    p.getCategoria(),
                    estado
                });
            }
        }
    }

    private void reporteEstadisticas() {
        vista.getModeloReporte().setColumnIdentifiers(new Object[]{"Estadística", "Valor"});
        vista.getModeloReporte().setRowCount(0);

        int totalProductos = inventario.getProductos().size();
        int totalClientes = inventario.getClientes().size();
        int totalVentas = inventario.getVentas().size();
        double montoTotal = inventario.getTotalVentas();
        double promedio = totalVentas > 0 ? montoTotal / totalVentas : 0;

        vista.getModeloReporte().addRow(new Object[]{"Total de Productos", totalProductos});
        vista.getModeloReporte().addRow(new Object[]{"Total de Clientes", totalClientes});
        vista.getModeloReporte().addRow(new Object[]{"Total de Ventas", totalVentas});
        vista.getModeloReporte().addRow(new Object[]{"Monto Total Vendido", String.format("$%.2f", montoTotal)});
        vista.getModeloReporte().addRow(new Object[]{"Promedio por Venta", String.format("$%.2f", promedio)});
    }

    private void reporteListaProductos() {
        vista.getModeloReporte().setColumnIdentifiers(new Object[]{"ID", "Nombre", "Descripción", "Precio", "Stock"});
        vista.getModeloReporte().setRowCount(0);

        for (Producto p : inventario.getProductos()) {
            vista.getModeloReporte().addRow(new Object[]{
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                String.format("$%.2f", p.getPrecio()),
                p.getStock()
            });
        }
    }

    private void reporteListaClientes() {
        vista.getModeloReporte().setColumnIdentifiers(new Object[]{"ID", "Nombre", "Teléfono", "Email", "Dirección"});
        vista.getModeloReporte().setRowCount(0);

        for (Cliente c : inventario.getClientes()) {
            vista.getModeloReporte().addRow(new Object[]{
                c.getId(),
                c.getNombre(),
                c.getTelefono(),
                c.getEmail(),
                c.getDireccion()
            });
        }
    }

    public void cargarEstadisticas() {
        int totalProductos = inventario.getProductos().size();
        int productosVendidos = inventario.getTotalProductosVendidos();
        double totalVentas = inventario.getTotalVentas();

        String texto = String.format("Total Ventas: $%.2f | Productos Vendidos: %d | Total Productos: %d",
            totalVentas, productosVendidos, totalProductos);
        vista.getLblEstadisticas().setText(texto);
    }

    private void configurarEventos() {
        vista.getBtnGenerar().addActionListener(e -> generarReporte());
    }
}