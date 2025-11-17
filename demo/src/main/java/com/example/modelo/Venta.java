package com.example.modelo;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Venta {
    private static int contadorId = 1;
    private int id;
    private Cliente cliente;
    private List<ItemVenta> items;
    private LocalDateTime fecha;
    private double total;

    public Venta(Cliente cliente, List<ItemVenta> items) {
        this.id = contadorId++;
        this.cliente = cliente;
        this.items = new ArrayList<>(items);
        this.fecha = LocalDateTime.now();
        calcularTotal();
    }

    private void calcularTotal() {
        double subtotal = 0;
        for (ItemVenta item : items) {
            subtotal += item.getSubtotal();
        }
        this.total = subtotal * 1.16;
    }

    public int getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<ItemVenta> getItems() {
        return items;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public double getTotal() {
        return total;
    }

    public double getSubtotal() {
        return total / 1.16;
    }

    public double getIVA() {
        return total - getSubtotal();
    }

    @Override
    public String toString() {
        @SuppressWarnings("unused")
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return "Venta #" + id + " - " + cliente.getNombre() + " - $" + String.format("%.2f", total);
    }
}