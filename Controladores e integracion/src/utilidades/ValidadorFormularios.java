package utilidades;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * Clase utilitaria para validar datos de formularios
 * @author Dairo Narvaez
 */
public class ValidadorFormularios {
    
    // Expresiones regulares
    private static final String REGEX_EMAIL = "^[A-Za-z0-9+_.-]+@(.+)$";
    private static final String REGEX_TELEFONO = "^[0-9]{3}-[0-9]{4}$|^[0-9]{10}$";
    private static final String REGEX_NUMERO = "^[0-9]+(\\.[0-9]+)?$";
    
    /**
     * Valida que un campo de texto no esté vacío
     */
    public static boolean validarCampoTexto(String texto, String nombreCampo) {
        if (texto == null || texto.trim().isEmpty()) {
            System.err.println("❌ Validación fallida: " + nombreCampo + " está vacío");
            return false;
        }
        return true;
    }
    
    /**
     * Valida el formato de un email
     */
    public static boolean validarEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        Pattern pattern = Pattern.compile(REGEX_EMAIL);
        Matcher matcher = pattern.matcher(email);
        
        boolean esValido = matcher.matches();
        if (!esValido) {
            System.err.println("❌ Email inválido: " + email);
        }
        return esValido;
    }
    
    /**
     * Valida el formato de un teléfono (555-1234 o 5551234567)
     */
    public static boolean validarTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            return false;
        }
        
        Pattern pattern = Pattern.compile(REGEX_TELEFONO);
        Matcher matcher = pattern.matcher(telefono);
        
        return matcher.matches();
    }
    
    /**
     * Valida que un texto sea un número válido
     */
    public static boolean validarNumero(String numero) {
        if (numero == null || numero.trim().isEmpty()) {
            return false;
        }
        
        try {
            Double.parseDouble(numero);
            return true;
        } catch (NumberFormatException e) {
            System.err.println("❌ No es un número válido: " + numero);
            return false;
        }
    }
    
    /**
     * Valida que un número esté dentro de un rango
     */
    public static boolean validarRango(double numero, double min, double max) {
        boolean esValido = numero >= min && numero <= max;
        if (!esValido) {
            System.err.println("❌ Número fuera de rango: " + numero + 
                             " (debe estar entre " + min + " y " + max + ")");
        }
        return esValido;
    }
    
    /**
     * Valida que un texto tenga una longitud mínima
     */
    public static boolean validarLongitudMinima(String texto, int minimo) {
        if (texto == null) {
            return false;
        }
        
        boolean esValido = texto.length() >= minimo;
        if (!esValido) {
            System.err.println("❌ Texto muy corto: debe tener al menos " + 
                             minimo + " caracteres");
        }
        return esValido;
    }
    
    /**
     * Valida que un texto tenga una longitud máxima
     */
    public static boolean validarLongitudMaxima(String texto, int maximo) {
        if (texto == null) {
            return true;
        }
        
        boolean esValido = texto.length() <= maximo;
        if (!esValido) {
            System.err.println("❌ Texto muy largo: debe tener máximo " + 
                             maximo + " caracteres");
        }
        return esValido;
    }
    
    /**
     * Valida que un precio sea positivo
     */
    public static boolean validarPrecio(double precio) {
        boolean esValido = precio > 0;
        if (!esValido) {
            System.err.println("❌ Precio inválido: debe ser mayor a 0");
        }
        return esValido;
    }
    
    /**
     * Valida que un stock no sea negativo
     */
    public static boolean validarStock(int stock) {
        boolean esValido = stock >= 0;
        if (!esValido) {
            System.err.println("❌ Stock inválido: no puede ser negativo");
        }
        return esValido;
    }
    
    /**
     * Valida que solo contenga letras y espacios
     */
    public static boolean validarSoloLetras(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return false;
        }
        
        boolean esValido = texto.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$");
        if (!esValido) {
            System.err.println("❌ Debe contener solo letras: " + texto);
        }
        return esValido;
    }
    
    /**
     * Valida que solo contenga números
     */
    public static boolean validarSoloNumeros(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return false;
        }
        
        boolean esValido = texto.matches("^[0-9]+$");
        if (!esValido) {
            System.err.println("❌ Debe contener solo números: " + texto);
        }
        return esValido;
    }
    
    /**
     * Elimina espacios en blanco al inicio y final
     */
    public static String limpiarTexto(String texto) {
        return texto == null ? "" : texto.trim();
    }
    
    /**
     * Capitaliza la primera letra de cada palabra
     */
    public static String capitalizarPalabras(String texto) {
        if (texto == null || texto.isEmpty()) {
            return texto;
        }
        
        String[] palabras = texto.toLowerCase().split("\\s+");
        StringBuilder resultado = new StringBuilder();
        
        for (String palabra : palabras) {
            if (!palabra.isEmpty()) {
                resultado.append(Character.toUpperCase(palabra.charAt(0)))
                         .append(palabra.substring(1))
                         .append(" ");
            }
        }
        
        return resultado.toString().trim();
    }
}