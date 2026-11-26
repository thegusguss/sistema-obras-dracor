package pe.dracor.sgsao.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

/** Las descargas usan el tipo de la extension, no el que envio el navegador al subir el archivo. */
class DocumentoControllerTest {

    @Test
    void elTipoSeDeduceDeLaExtension() {
        assertEquals(MediaType.APPLICATION_PDF, DocumentoController.tipoPorExtension("Contrato.PDF"));
        assertEquals(MediaType.IMAGE_PNG, DocumentoController.tipoPorExtension("foto.png"));
        assertEquals(MediaType.APPLICATION_OCTET_STREAM, DocumentoController.tipoPorExtension("sin_extension"));
    }

    @Test
    void unArchivoNoSeSirveComoHtmlAunqueSeHayaSubidoAsi() {
        var r = DocumentoController.respuesta(new ByteArrayResource(new byte[0]), "foto.png", "text/html");
        assertEquals(MediaType.IMAGE_PNG, r.getHeaders().getContentType());
        assertEquals("nosniff", r.getHeaders().getFirst("X-Content-Type-Options"));
    }

    @Test
    void losArchivosDeOfficeSeDescarganNoSeAbrenEnElNavegador() {
        var r = DocumentoController.respuesta(new ByteArrayResource(new byte[0]), "acta.docx", null);
        assertTrue(r.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION).startsWith("attachment"));
    }
}
