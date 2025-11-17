package com.example.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Inventario {
    private static Inventario instancia;
    private List<Producto> productos;
    private List<Cliente> clientes;
    private List<Venta> ventas;

    private Inventario() {
        this.productos = new ArrayList<>();
        this.clientes = new ArrayList<>();
        this.ventas = new ArrayList<>();
        inicializarDatos();
    }

    public static Inventario getInstance() {
        if (instancia == null) {
            instancia = new Inventario();
        }
        return instancia;
    }

    private void inicializarDatos() {
        productos.add(new Producto("Laptop Pro", "Laptop 15 pulgadas", 1200.00, 5, "Electrónica"));
        productos.add(new Producto("Mouse Inalámbrico", "Mouse USB", 25.00, 50, "Accesorios"));
        productos.add(new Producto("Teclado Mecánico", "Teclado RGB", 75.00, 15, "Accesorios"));
        productos.add(new Producto("Monitor 24\"", "Monitor Full HD", 250.00, 8, "Electrónica"));
        productos.add(new Producto("Audífonos", "Audífonos Bluetooth", 80.00, 20, "Audio"));

        clientes.add(new Cliente("Juan Pérez", "300-1234567", "juan@email.com", "Calle 1 #123"));
        clientes.add(new Cliente("María García", "310-7654321", "maria@email.com", "Calle 2 #456"));
        clientes.add(new Cliente("Carlos López", "320-5555555", "carlos@email.com", "Calle 3 #789"));
    }

    public void agregarProducto(Producto producto) {
        productos.add(producto);
    }

    public void eliminarProducto(int id) {
        productos.removeIf(p -> p.getId() == id);
    }

    public Producto buscarProducto(int id) {
        return productos.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }

    public List<Producto> buscarProductosPorNombre(String nombre) {
        return productos.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public void agregarCliente(Cliente cliente) {
        clientes.add(cliente);
    }

    public void eliminarCliente(int id) {
        clientes.removeIf(c -> c.getId() == id);
    }

    public Cliente buscarCliente(int id) {
        return clientes.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
    }

    public List<Cliente> getClientes() {
        return clientes;
    }

    public void registrarVenta(Venta venta) {
        for (ItemVenta item : venta.getItems()) {
            item.getProducto().disminuirStock(item.getCantidad());
        }
        ventas.add(venta);
    }

    public List<Venta> getVentas() {
        return ventas;
    }

    public double getTotalVentas() {
        return ventas.stream().mapToDouble(Venta::getTotal).sum();
    }

    public int getTotalProductosVendidos() {
        return ventas.stream()
                .flatMap(v -> v.getItems().stream())
                .mapToInt(ItemVenta::getCantidad)
                .sum();
    }
}
