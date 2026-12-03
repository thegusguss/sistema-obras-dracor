package pe.dracor.sgsao.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Exporta un reporte a PDF (A4 horizontal) con la libreria OpenPDF (RF-19, RF-20). */
public final class ExportadorPdf {

    // Clase de utilidades: no se instancia
    private ExportadorPdf() {
    }

    /** Convierte la tabla del reporte en los bytes de un archivo PDF. (RF-19, RF-20) */
    public static byte[] generar(ReporteTabla tabla) {
        try {
            ByteArrayOutputStream salida = new ByteArrayOutputStream();    // PDF en memoria
            // A4 horizontal con margenes (izq, der, arriba, abajo)
            Document doc = new Document(PageSize.A4.rotate(), 28, 28, 30, 30);
            PdfWriter.getInstance(doc, salida);    // conecta el documento con la salida
            doc.open();

            // --- Fuentes usadas en el reporte ---
            Font empresa = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new Color(120, 120, 120));
            Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(24, 54, 97));
            Font sub = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(90, 90, 90));
            Font cab = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.WHITE);
            Font cuerpo = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);

            // --- Encabezado: empresa, titulo y subtitulo con fecha y total ---
            doc.add(new Paragraph("DRACOR - Sistema de Gestión y Seguimiento del Avance de Obras", empresa));
            doc.add(new Paragraph(tabla.getTitulo(), titulo));
            String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            Paragraph s = new Paragraph(tabla.getSubtitulo() + "  |  Generado el " + fecha + "  |  Total de registros: "
                    + tabla.getFilas().size(), sub);
            s.setSpacingAfter(10);                 // espacio antes de la tabla
            doc.add(s);

            // --- Tabla: una columna por cabecera ---
            int n = tabla.getCabeceras().size();
            PdfPTable t = new PdfPTable(n);
            t.setWidthPercentage(100);             // ocupa todo el ancho
            t.setHeaderRows(1);                    // repite la cabecera en cada pagina
            for (String c : tabla.getCabeceras()) {
                PdfPCell cell = new PdfPCell(new Phrase(c, cab));
                cell.setBackgroundColor(new Color(24, 54, 97));    // azul DRACOR
                cell.setPadding(5);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                t.addCell(cell);
            }
            // Filas de datos con color alterno (efecto cebra)
            boolean par = false;
            for (List<String> fila : tabla.getFilas()) {
                for (String v : fila) {
                    PdfPCell cell = new PdfPCell(new Phrase(v == null ? "" : v, cuerpo));
                    cell.setPadding(4);
                    if (par) {
                        cell.setBackgroundColor(new Color(243, 246, 251));
                    }
                    t.addCell(cell);
                }
                par = !par;                        // alterna el color
            }
            doc.add(t);
            doc.close();                           // finaliza el PDF
            return salida.toByteArray();           // bytes para la descarga
        } catch (DocumentException e) {
            throw new IllegalStateException("No se pudo generar el PDF: " + e.getMessage(), e);
        }
    }
}
