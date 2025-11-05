package utilidades;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

/**
 * Clase utilitaria para configurar la apariencia de las tablas
 * @author Dairo Narvaez
 */
public class ConfiguradorTablas {
    
    // Colores
    private static final Color COLOR_HEADER = new Color(102, 126, 234);
    private static final Color COLOR_HEADER_TEXT = Color.WHITE;
    private static final Color COLOR_ROW_EVEN = Color.WHITE;
    private static final Color COLOR_ROW_ODD = new Color(245, 245, 245);
    private static final Color COLOR_SELECTION = new Color(102, 126, 234, 100);
    
    /**
     * Configura una tabla con estilo moderno
     */
    public static void configurarTabla(JTable tabla) {
        // Configuración general
        tabla.setRowHeight(28);
        tabla.setShowGrid(true);
        tabla.setGridColor(new Color(230, 230, 230));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Encabezado
        JTableHeader header = tabla.getTableHeader();
        header.setBackground(COLOR_HEADER);
        header.setForeground(COLOR_HEADER_TEXT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) header.getDefaultRenderer())
            .setHorizontalAlignment(JLabel.CENTER);
        
        // Filas alternadas
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                
                Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
                
                if (isSelected) {
                    c.setBackground(COLOR_SELECTION);
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(row % 2 == 0 ? COLOR_ROW_EVEN : COLOR_ROW_ODD);
                    c.setForeground(Color.BLACK);
                }
                
                // Centrar contenido numérico
                if (value instanceof Number) {
                    ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                } else {
                    ((JLabel) c).setHorizontalAlignment(JLabel.LEFT);
                }
                
                return c;
            }
        });
        
        // Ajustar ancho de columnas automáticamente
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        
        // Permitir scroll horizontal si es necesario
        tabla.setAutoCreateRowSorter(true);
        
        System.out.println("✓ Tabla configurada con estilo moderno");
    }
    
    /**
     * Ajusta el ancho de las columnas según el contenido
     */
    public static void ajustarAnchoColumnas(JTable tabla) {
        TableColumnModel columnModel = tabla.getColumnModel();
        
        for (int column = 0; column < tabla.getColumnCount(); column++) {
            TableColumn tableColumn = columnModel.getColumn(column);
            int preferredWidth = tableColumn.getMinWidth();
            int maxWidth = tableColumn.getMaxWidth();
            
            // Calcular ancho del encabezado
            TableCellRenderer headerRenderer = tableColumn.getHeaderRenderer();
            if (headerRenderer == null) {
                headerRenderer = tabla.getTableHeader().getDefaultRenderer();
            }
            
            Component headerComp = headerRenderer.getTableCellRendererComponent(
                tabla, tableColumn.getHeaderValue(), false, false, 0, column);
            preferredWidth = Math.max(preferredWidth, headerComp.getPreferredSize().width);
            
            // Calcular ancho del contenido
            for (int row = 0; row < tabla.getRowCount(); row++) {
                TableCellRenderer cellRenderer = tabla.getCellRenderer(row, column);
                Component c = tabla.prepareRenderer(cellRenderer, row, column);
                int width = c.getPreferredSize().width + tabla.getIntercellSpacing().width;
                preferredWidth = Math.max(preferredWidth, width);
                
                if (preferredWidth >= maxWidth) {
                    preferredWidth = maxWidth;
                    break;
                }
            }
            
            tableColumn.setPreferredWidth(preferredWidth + 10);
        }
    }
    
    /**
     * Configura una columna específica con ancho fijo
     */
    public static void setAnchoColumna(JTable tabla, int columna, int ancho) {
        TableColumn column = tabla.getColumnModel().getColumn(columna);
        column.setPreferredWidth(ancho);
        column.setMinWidth(ancho);
        column.setMaxWidth(ancho);
    }
    
    /**
     * Centra el contenido de una columna específica
     */
    public static void centrarColumna(JTable tabla, int columna) {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tabla.getColumnModel().getColumn(columna).setCellRenderer(centerRenderer);
    }
    
    /**
     * Hace que una tabla sea de solo lectura (no editable)
     */
    public static void hacerSoloLectura(JTable tabla) {
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
        tabla.setModel(new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }
    
    /**
     * Exporta la tabla a un String en formato CSV
     */
    public static String exportarACSV(JTable tabla) {
        StringBuilder csv = new StringBuilder();
        
        // Encabezados
        for (int col = 0; col < tabla.getColumnCount(); col++) {
            csv.append(tabla.getColumnName(col));
            if (col < tabla.getColumnCount() - 1) {
                csv.append(",");
            }
        }
        csv.append("\n");
        
        // Datos
        for (int row = 0; row < tabla.getRowCount(); row++) {
            for (int col = 0; col < tabla.getColumnCount(); col++) {
                Object valor = tabla.getValueAt(row, col);
                csv.append(valor != null ? valor.toString() : "");
                if (col < tabla.getColumnCount() - 1) {
                    csv.append(",");
                }
            }
            csv.append("\n");
        }
        
        return csv.toString();
    }
}