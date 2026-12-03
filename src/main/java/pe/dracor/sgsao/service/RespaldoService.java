package pe.dracor.sgsao.service;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * RNF-08: copia de seguridad diaria de la base de datos y de los archivos adjuntos.
 * Genera un ZIP en la carpeta de respaldos con el volcado SQL (mysqldump) y la carpeta de archivos,
 * y conserva solo los últimos respaldos configurados.
 */
@Service
public class RespaldoService {

    private static final Logger LOG = LoggerFactory.getLogger(RespaldoService.class);
    // Sello de fecha y hora para el nombre del ZIP
    private static final DateTimeFormatter SELLO = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final boolean activo;              // respaldo automatico encendido
    private final Path carpetaRespaldos;       // donde se guardan los ZIP
    private final Path carpetaArchivos;        // carpeta uploads a respaldar
    private final String mysqldump;            // ruta del ejecutable mysqldump
    private final String urlBd;                // URL JDBC de la base de datos
    private final String usuarioBd;            // usuario de MySQL
    private final String claveBd;              // clave de MySQL
    private final int conservar;               // cuantos respaldos se guardan

    // Lee toda la configuracion desde application.properties
    public RespaldoService(@Value("${dracor.respaldo.activo:true}") boolean activo,
                           @Value("${dracor.respaldo.dir:backups}") String carpetaRespaldos,
                           @Value("${dracor.uploads.dir:uploads}") String carpetaArchivos,
                           @Value("${dracor.respaldo.mysqldump:C:/xampp/mysql/bin/mysqldump.exe}") String mysqldump,
                           @Value("${dracor.respaldo.conservar:14}") int conservar,
                           @Value("${spring.datasource.url}") String urlBd,
                           @Value("${spring.datasource.username}") String usuarioBd,
                           @Value("${spring.datasource.password:}") String claveBd) {
        this.activo = activo;
        this.carpetaRespaldos = Paths.get(carpetaRespaldos).toAbsolutePath().normalize();
        this.carpetaArchivos = Paths.get(carpetaArchivos).toAbsolutePath().normalize();
        this.mysqldump = mysqldump;
        this.conservar = Math.max(conservar, 1);           // al menos 1 respaldo
        this.urlBd = urlBd;
        this.usuarioBd = usuarioBd;
        this.claveBd = claveBd;
    }

    /** Se ejecuta todos los días a la hora configurada (por defecto, 23:00). (RNF-08) */
    @Scheduled(cron = "${dracor.respaldo.cron:0 0 23 * * *}")
    public void respaldoProgramado() {
        if (!activo) {
            return;                                        // respaldo desactivado
        }
        try {
            Path zip = generarRespaldo();
            LOG.info("Respaldo generado: {}", zip);
        } catch (Exception e) {
            LOG.error("No se pudo generar el respaldo diario", e);  // no detiene el sistema
        }
    }

    /** Genera el respaldo y devuelve la ruta del ZIP creado. (RNF-08) */
    public synchronized Path generarRespaldo() throws IOException, InterruptedException {
        Files.createDirectories(carpetaRespaldos);         // crea la carpeta si no existe
        Path zip = carpetaRespaldos.resolve("respaldo_dracor_" + LocalDateTime.now().format(SELLO) + ".zip");
        Path sql = Files.createTempFile("dracor_db_", ".sql");     // volcado temporal
        try {
            boolean conBd = volcarBaseDeDatos(sql);        // ejecuta mysqldump
            try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(zip))) {
                // 1) Agrega el volcado SQL si se pudo generar
                if (conBd) {
                    agregar(out, sql, nombreBaseDeDatos() + ".sql");
                }
                // 2) Agrega todos los archivos de uploads conservando sus carpetas
                if (Files.isDirectory(carpetaArchivos)) {
                    try (Stream<Path> archivos = Files.walk(carpetaArchivos)) {
                        for (Path p : (Iterable<Path>) archivos.filter(Files::isRegularFile)::iterator) {
                            agregar(out, p, "uploads/" + carpetaArchivos.relativize(p).toString().replace('\\', '/'));
                        }
                    }
                }
            }
        } finally {
            Files.deleteIfExists(sql);                     // borra el temporal siempre
        }
        depurarAntiguos();                                 // elimina respaldos viejos
        return zip;
    }

    // Ejecuta mysqldump y escribe el SQL en "destino"; devuelve false si no se pudo (RNF-08)
    private boolean volcarBaseDeDatos(Path destino) throws IOException, InterruptedException {
        // Se usa la ruta configurada; para buscarlo en el PATH, configure solo "mysqldump"
        String ejecutable = mysqldump;
        // Parametros: servidor, usuario, volcado consistente y codificacion UTF-8
        List<String> cmd = new ArrayList<>(List.of(ejecutable, "--host=" + host(), "--port=" + puerto(),
                "--user=" + usuarioBd, "--single-transaction", "--routines", "--default-character-set=utf8mb4",
                "--result-file=" + destino, nombreBaseDeDatos()));
        ProcessBuilder pb = new ProcessBuilder(cmd).redirectErrorStream(true);
        if (claveBd != null && !claveBd.isEmpty()) {
            pb.environment().put("MYSQL_PWD", claveBd); // evita mostrar la clave en la linea de comandos
        }
        Process proceso;
        try {
            proceso = pb.start();                          // inicia mysqldump
        } catch (IOException e) {
            LOG.warn("No se encontró mysqldump ({}); el respaldo solo incluirá los archivos adjuntos.", ejecutable);
            return false;
        }
        String salida = new String(proceso.getInputStream().readAllBytes());   // mensajes del proceso
        if (!proceso.waitFor(5, TimeUnit.MINUTES)) {       // espera maximo 5 minutos
            proceso.destroyForcibly();
            LOG.warn("mysqldump tardó demasiado; se omite el volcado de la base de datos.");
            return false;
        }
        if (proceso.exitValue() != 0) {                    // codigo distinto de 0 = error
            LOG.warn("mysqldump terminó con código {}: {}", proceso.exitValue(), salida.trim());
            return false;
        }
        return true;
    }

    // Copia un archivo dentro del ZIP con el nombre indicado (RNF-08)
    private void agregar(ZipOutputStream out, Path archivo, String nombre) throws IOException {
        out.putNextEntry(new ZipEntry(nombre));
        Files.copy(archivo, (OutputStream) out);
        out.closeEntry();
    }

    // Conserva los N respaldos mas recientes y borra el resto (RNF-08)
    private void depurarAntiguos() throws IOException {
        try (Stream<Path> zips = Files.list(carpetaRespaldos)) {
            // El sello de fecha en el nombre permite ordenar del mas nuevo al mas viejo
            List<Path> lista = zips
                    .filter(p -> p.getFileName().toString().startsWith("respaldo_dracor_"))
                    .sorted(Comparator.comparing(Path::getFileName).reversed())
                    .toList();
            for (int i = conservar; i < lista.size(); i++) {
                Files.deleteIfExists(lista.get(i));
            }
        }
    }

    // ----- Lectura de la URL JDBC: jdbc:mysql://host:puerto/base?parametros -----

    // Quita "jdbc:mysql://" y los parametros: queda "host:puerto/base" (RNF-08)
    private String sinPrefijo() {
        String s = urlBd.substring(urlBd.indexOf("//") + 2);
        int q = s.indexOf('?');
        return q >= 0 ? s.substring(0, q) : s;
    }

    // Nombre de la base de datos (lo que va despues de la barra) (RNF-08)
    String nombreBaseDeDatos() {
        String s = sinPrefijo();
        return s.substring(s.indexOf('/') + 1);
    }

    // Servidor (antes de los dos puntos) (RNF-08)
    String host() {
        String hp = sinPrefijo().split("/")[0];
        return hp.contains(":") ? hp.substring(0, hp.indexOf(':')) : hp;
    }

    // Puerto (despues de los dos puntos); 3306 si no se indica (RNF-08)
    String puerto() {
        String hp = sinPrefijo().split("/")[0];
        return hp.contains(":") ? hp.substring(hp.indexOf(':') + 1) : "3306";
    }
}
