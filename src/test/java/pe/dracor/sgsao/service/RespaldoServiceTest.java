package pe.dracor.sgsao.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** RNF-08: respaldo de la base de datos y de los archivos adjuntos. */
class RespaldoServiceTest {

    private static final String URL = "jdbc:mysql://localhost:3307/dracor_db?useSSL=false";

    @TempDir
    Path tmp;

    private RespaldoService servicio(String mysqldump, int conservar) {
        return new RespaldoService(true, tmp.resolve("backups").toString(), tmp.resolve("uploads").toString(),
                mysqldump, conservar, URL, "root", "");
    }

    // RNF-08: lee servidor, puerto y base de la URL
    @Test
    void leeLosDatosDeConexionDeLaUrl() {
        RespaldoService s = servicio("mysqldump", 14);
        assertEquals("dracor_db", s.nombreBaseDeDatos());
        assertEquals("localhost", s.host());
        assertEquals("3307", s.puerto());
    }

    // RNF-08: el ZIP incluye adjuntos y borra los viejos
    @Test
    void incluyeLosArchivosAdjuntosYConservaSoloLosUltimos() throws Exception {
        Path uploads = Files.createDirectories(tmp.resolve("uploads/2026"));
        Files.writeString(uploads.resolve("a.pdf"), "contenido");
        // ejecutable inexistente: el respaldo se genera solo con los archivos
        RespaldoService s = servicio(tmp.resolve("no-existe/mysqldump.exe").toString(), 2);

        Path zip = s.generarRespaldo();
        List<String> entradas = new ArrayList<>();
        try (ZipInputStream in = new ZipInputStream(Files.newInputStream(zip))) {
            ZipEntry e;
            while ((e = in.getNextEntry()) != null) {
                entradas.add(e.getName());
            }
        }
        assertTrue(entradas.contains("uploads/2026/a.pdf"), entradas.toString());

        Thread.sleep(1100);
        s.generarRespaldo();
        Thread.sleep(1100);
        s.generarRespaldo();
        try (var lista = Files.list(tmp.resolve("backups"))) {
            assertEquals(2, lista.count());
        }
    }
}
