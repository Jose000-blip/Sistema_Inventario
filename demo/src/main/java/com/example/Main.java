package com.example;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.example.controlador.ControladorPrincipal;
import com.example.vista.VentanaPrincipal;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            VentanaPrincipal ventana = new VentanaPrincipal();
            new ControladorPrincipal(ventana);
            
            System.out.println("✓ Aplicación iniciada correctamente");
        });
    }
}