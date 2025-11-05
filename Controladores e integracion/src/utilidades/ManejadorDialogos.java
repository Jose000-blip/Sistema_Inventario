package utilidades;

import javax.swing.*;
import java.awt.*;

/**
 * Clase utilitaria para mostrar diálogos y mensajes al usuario
 * @author Dairo Narvaez
 */
public class ManejadorDialogos {
    
    /**
     * Muestra un mensaje de éxito
     */
    public static void mostrarExito(JFrame ventana, String mensaje) {
        JOptionPane.showMessageDialog(
            ventana,
            mensaje,
            "Éxito",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    /**
     * Muestra un mensaje de error
     */
    public static void mostrarError(JFrame ventana, String mensaje) {
        JOptionPane.showMessageDialog(
            ventana,
            mensaje,
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
    
    /**
     * Muestra un mensaje de advertencia
     */
    public static void mostrarAdvertencia(JFrame ventana, String mensaje) {
        JOptionPane.showMessageDialog(
            ventana,
            mensaje,
            "Advertencia",
            JOptionPane.WARNING_MESSAGE
        );
    }
    
    /**
     * Muestra un mensaje de información
     */
    public static void mostrarInformacion(JFrame ventana, String mensaje) {
        JOptionPane.showMessageDialog(
            ventana,
            mensaje,
            "Información",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    /**
     * Muestra un diálogo de confirmación
     * @return true si el usuario confirmó, false si no
     */
    public static boolean confirmar(JFrame ventana, String mensaje) {
        int respuesta = JOptionPane.showConfirmDialog(
            ventana,
            mensaje,
            "Confirmar",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        return respuesta == JOptionPane.YES_OPTION;
    }
    
    /**
     * Muestra un diálogo de confirmación con opciones Sí/No/Cancelar
     * @return 0=Sí, 1=No, 2=Cancelar
     */
    public static int confirmarConCancelar(JFrame ventana, String mensaje) {
        return JOptionPane.showConfirmDialog(
            ventana,
            mensaje,
            "Confirmar",
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
    }
    
    /**
     * Solicita al usuario que ingrese un texto
     * @return El texto ingresado o null si canceló
     */
    public static String pedirTexto(JFrame ventana, String mensaje) {
        return JOptionPane.showInputDialog(
            ventana,
            mensaje,
            "Entrada de datos",
            JOptionPane.QUESTION_MESSAGE
        );
    }
    
    /**
     * Solicita al usuario que ingrese un texto con valor inicial
     */
    public static String pedirTexto(JFrame ventana, String mensaje, String valorInicial) {
        return (String) JOptionPane.showInputDialog(
            ventana,
            mensaje,
            "Entrada de datos",
            JOptionPane.QUESTION_MESSAGE,
            null,
            null,
            valorInicial
        );
    }
    
    /**
     * Muestra un diálogo personalizado con múltiples opciones
     */
    public static int mostrarOpciones(JFrame ventana, String mensaje, 
                                      String titulo, String[] opciones) {
        return JOptionPane.showOptionDialog(
            ventana,
            mensaje,
            titulo,
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            opciones,
            opciones[0]
        );
    }
    
    /**
     * Muestra un mensaje de error fatal y cierra la aplicación
     */
    public static void errorFatal(String mensaje) {
        JOptionPane.showMessageDialog(
            null,
            mensaje,
            "Error Fatal",
            JOptionPane.ERROR_MESSAGE
        );
        System.exit(1);
    }
    
    /**
     * Muestra un diálogo con barra de progreso (para operaciones largas)
     */
    public static JDialog crearDialogoProgreso(JFrame ventana, String mensaje) {
        JDialog dialogo = new JDialog(ventana, "Procesando...", true);
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel label = new JLabel(mensaje);
        label.setHorizontalAlignment(JLabel.CENTER);
        
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        
        panel.add(label, BorderLayout.NORTH);
        panel.add(progressBar, BorderLayout.CENTER);
        
        dialogo.add(panel);
        dialogo.setSize(300, 120);
        dialogo.setLocationRelativeTo(ventana);
        dialogo.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        
        return dialogo;
    }
}