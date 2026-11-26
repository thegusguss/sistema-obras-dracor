package pe.dracor.sgsao.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/** Guarda los archivos adjuntos en una carpeta local (RNF-11: PDF, Word, Excel, JPG y PNG de hasta 10 MB). */
@Component
public class AlmacenArchivos {

    private static final Set<String> EXTENSIONES = Set.of("pdf", "doc", "docx", "xls", "xlsx", "jpg", "jpeg", "png");
    private static final long MAX_BYTES = 10L * 1024 * 1024;

    private final Path raiz;

    public AlmacenArchivos(@Value("${dracor.uploads.dir:uploads}") String directorio) {
        this.raiz = Paths.get(directorio).toAbsolutePath().normalize();
    }

    public static class Guardado {
        public final String original;
        public final String guardado;
        public final String contentType;
        public final long tamano;

        Guardado(String original, String guardado, String contentType, long tamano) {
            this.original = original;
            this.guardado = guardado;
            this.contentType = contentType;
            this.tamano = tamano;
        }
    }

    public Guardado guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ReglaNegocioException("Seleccione un archivo para adjuntar.");
        }
        if (archivo.getSize() > MAX_BYTES) {
            throw new ReglaNegocioException("El archivo supera el tamaño máximo de 10 MB.");
        }
        String original = archivo.getOriginalFilename() == null ? "archivo" : Paths.get(archivo.getOriginalFilename()).getFileName().toString();
        String ext = "";
        int punto = original.lastIndexOf('.');
        if (punto >= 0) {
            ext = original.substring(punto + 1).toLowerCase(Locale.ROOT);
        }
        if (!EXTENSIONES.contains(ext)) {
            throw new ReglaNegocioException("Tipo de archivo no permitido. Use PDF, Word, Excel, JPG o PNG.");
        }
        String subcarpeta = String.valueOf(LocalDate.now().getYear());
        String nombre = subcarpeta + "/" + UUID.randomUUID() + "." + ext;
        try {
            Path destino = raiz.resolve(nombre).normalize();
            Files.createDirectories(destino.getParent());
            try (InputStream in = archivo.getInputStream()) {
                Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo guardar el archivo: " + e.getMessage());
        }
        return new Guardado(original, nombre, archivo.getContentType(), archivo.getSize());
    }

    public Resource cargar(String guardado) {
        Path ruta = raiz.resolve(guardado).normalize();
        if (!ruta.startsWith(raiz) || !Files.exists(ruta)) {
            throw new ReglaNegocioException("El archivo ya no está disponible en el servidor.");
        }
        return new PathResource(ruta);
    }
}
