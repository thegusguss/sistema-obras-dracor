package pe.dracor.sgsao.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

/** RF-07: las descargas usan el tipo de la extension, no el que envio el navegador al subir el archivo. */
class DocumentoControllerTest {

    // RF-07: el tipo se deduce de la extension
    @Test
    void elTipoSeDeduceDeLaExtension() {
        assertEquals(MediaType.APPLICATION_PDF, DocumentoController.tipoPorExtension("Contrato.PDF"));
        assertEquals(MediaType.IMAGE_PNG, DocumentoController.tipoPorExtension("foto.png"));
        assertEquals(MediaType.APPLICATION_OCTET_STREAM, DocumentoController.tipoPorExtension("sin_extension"));
    }

    // RF-07: un archivo nunca se muestra como HTML
    @Test
    void unArchivoNoSeSirveComoHtmlAunqueSeHayaSubidoAsi() {
        var r = DocumentoController.respuesta(new ByteArrayResource(new byte[0]), "foto.png", "text/html");
        assertEquals(MediaType.IMAGE_PNG, r.getHeaders().getContentType());
        assertEquals("nosniff", r.getHeaders().getFirst("X-Content-Type-Options"));
    }

    // RF-07: Word/Excel se descargan, no se abren
    @Test
    void losArchivosDeOfficeSeDescarganNoSeAbrenEnElNavegador() {
        var r = DocumentoController.respuesta(new ByteArrayResource(new byte[0]), "acta.docx", null);
        assertTrue(r.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION).startsWith("attachment"));
    }
}
