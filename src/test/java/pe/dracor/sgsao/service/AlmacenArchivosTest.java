package pe.dracor.sgsao.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

/** RNF-11: tipos y tamano de archivo permitidos; sin acceso fuera de la carpeta de archivos. */
class AlmacenArchivosTest {

    @TempDir
    Path carpeta;

    @Test
    void guardaUnPdfConUnNombreGeneradoPorElSistema() {
        AlmacenArchivos almacen = new AlmacenArchivos(carpeta.toString());
        AlmacenArchivos.Guardado g = almacen.guardar(
                new MockMultipartFile("archivo", "informe.pdf", "application/pdf", new byte[]{1, 2, 3}));
        assertEquals("informe.pdf", g.original);
        assertTrue(g.guardado.endsWith(".pdf"));
        assertTrue(Files.exists(carpeta.resolve(g.guardado)));
    }

    @Test
    void rechazaExtensionesNoPermitidas() {
        AlmacenArchivos almacen = new AlmacenArchivos(carpeta.toString());
        assertThrows(ReglaNegocioException.class, () -> almacen.guardar(
                new MockMultipartFile("archivo", "pagina.html", "text/html", new byte[]{1})));
        assertThrows(ReglaNegocioException.class, () -> almacen.guardar(
                new MockMultipartFile("archivo", "script.exe", "application/octet-stream", new byte[]{1})));
    }

    @Test
    void rechazaArchivosDeMasDe10Mb() {
        AlmacenArchivos almacen = new AlmacenArchivos(carpeta.toString());
        byte[] grande = new byte[10 * 1024 * 1024 + 1];
        assertThrows(ReglaNegocioException.class, () -> almacen.guardar(
                new MockMultipartFile("archivo", "foto.jpg", "image/jpeg", grande)));
    }

    @Test
    void noPermiteLeerArchivosFueraDeLaCarpeta() {
        AlmacenArchivos almacen = new AlmacenArchivos(carpeta.resolve("uploads").toString());
        assertThrows(ReglaNegocioException.class, () -> almacen.cargar("../secreto.txt"));
    }
}
