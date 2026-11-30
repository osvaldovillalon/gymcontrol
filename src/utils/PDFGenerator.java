/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utils;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
/**
 *
 * @author osval
 */
public class PDFGenerator {
    public static void generarReporteClientesPDF(List<Map<String, Object>> clientes, String titulo) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar reporte PDF");
        fileChooser.setSelectedFile(new java.io.File("reporte_clientes_" + 
            java.time.LocalDate.now() + ".pdf"));
        
        if (fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".pdf";
            }
            
            try {
                Document document = new Document();
                PdfWriter.getInstance(document, new FileOutputStream(filePath));
                document.open();
                
                // Título
                Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLUE);
                Paragraph title = new Paragraph("Rhino Gym - " + titulo, titleFont);
                title.setAlignment(Element.ALIGN_CENTER);
                title.setSpacingAfter(20);
                document.add(title);
                
                // Fecha de generación
                Font dateFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.GRAY);
                Paragraph date = new Paragraph("Generado el: " + 
                    java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), dateFont);
                date.setAlignment(Element.ALIGN_RIGHT);
                date.setSpacingAfter(20);
                document.add(date);
                
                if (clientes.isEmpty()) {
                    Paragraph empty = new Paragraph("No se encontraron registros", 
                        FontFactory.getFont(FontFactory.HELVETICA, 12));
                    document.add(empty);
                } else {
                    // Crear tabla
                    PdfPTable table = new PdfPTable(5);
                    table.setWidthPercentage(100);
                    table.setSpacingBefore(10f);
                    table.setSpacingAfter(10f);
                    
                    // Encabezados de tabla
                    String[] headers = {"Clave", "Nombre", "Email", "Celular", "Estatus"};
                    Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
                    
                    for (String header : headers) {
                        PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                        cell.setBackgroundColor(BaseColor.DARK_GRAY);
                        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                        cell.setPadding(5);
                        table.addCell(cell);
                    }
                    
                    // Datos de la tabla
                    Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9);
                    for (Map<String, Object> cliente : clientes) {
                        table.addCell(new Phrase(cliente.get("clave_registro").toString(), cellFont));
                        table.addCell(new Phrase(cliente.get("nombre_completo").toString(), cellFont));
                        table.addCell(new Phrase(cliente.get("email") != null ? cliente.get("email").toString() : "N/A", cellFont));
                        table.addCell(new Phrase(cliente.get("numero_celular").toString(), cellFont));
                        table.addCell(new Phrase(cliente.get("estatus").toString(), cellFont));
                    }
                    
                    document.add(table);
                    
                    // Estadísticas
                    Paragraph stats = new Paragraph("Total de registros: " + clientes.size(), 
                        FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10));
                    stats.setSpacingBefore(20);
                    document.add(stats);
                }
                
                document.close();
                
                JOptionPane.showMessageDialog(null, 
                    "Reporte PDF generado exitosamente:\n" + filePath,
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, 
                    "Error al generar PDF: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
