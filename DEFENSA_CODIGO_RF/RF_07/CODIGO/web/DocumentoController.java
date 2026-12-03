package pe.dracor.sgsao.web;

import java.nio.charset.StandardCharsets;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.dracor.sgsao.domain.Documento;
import pe.dracor.sgsao.domain.TipoDocumento;
import pe.dracor.sgsao.service.DocumentoService;
import pe.dracor.sgsao.service.ReglaNegocioException;
import pe.dracor.sgsao.util.Redireccion;

/** RF-07 y RF-08: documentos y tipos documentales. */
@Controller
public class DocumentoController {

    // Servicio con las reglas de documentos y tipos
    private final DocumentoService service;

    // Spring inyecta el servicio por constructor
    public DocumentoController(DocumentoService service) {
        this.service = service;
    }

    // ---------- Documentos (RF-07) ----------

    // GET /documentos: todos los documentos cargados (RF-07)
    @GetMapping("/documentos")
    public String lista(Model model) {
        model.addAttribute("documentos", service.todos());
        return "documentos/lista";
    }

    // POST /documentos/subir: carga un documento ligado a requerimiento, propuesta u obra (RF-07)
    @PostMapping("/documentos/subir")
    public String subir(@RequestParam("archivo") MultipartFile archivo, @RequestParam Long tipoId,
                        @RequestParam(required = false) String nombre,
                        @RequestParam(required = false) Long requerimientoId,
                        @RequestParam(required = false) Long propuestaId,
                        @RequestParam(required = false) Long obraId,
                        @RequestParam(required = false) String volver, RedirectAttributes ra) {
        try {
            service.subir(archivo, tipoId, nombre, requerimientoId, propuestaId, obraId);
            ra.addFlashAttribute("ok", "Documento cargado correctamente.");
        } catch (ReglaNegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return Redireccion.seguro(volver, "/documentos");      // vuelve a la pagina de origen
    }

    // POST /documentos/{id}/anular: los documentos no se borran, se anulan con motivo (RF-07)
    @PostMapping("/documentos/{id}/anular")
    public String anular(@PathVariable Long id, @RequestParam String motivo,
                         @RequestParam(required = false) String volver, RedirectAttributes ra) {
        try {
            service.anular(id, motivo);
            ra.addFlashAttribute("ok", "Documento anulado. Queda en el historial.");
        } catch (ReglaNegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return Redireccion.seguro(volver, "/documentos");
    }

    // GET /documentos/{id}/descargar: entrega el archivo de forma segura (RF-07)
    @GetMapping("/documentos/{id}/descargar")
    public ResponseEntity<Resource> descargar(@PathVariable Long id) {
        Documento d = service.obtener(id);
        Resource r = service.recurso(d);
        return respuesta(r, d.getArchivoOriginal(), d.getContentType());
    }

    // ---------- Tipos documentales (RF-08) ----------

    // GET /tipos-documento: lista de tipos (RF-08)
    @GetMapping("/tipos-documento")
    public String tipos(Model model) {
        model.addAttribute("tipos", service.todosLosTipos());
        return "documentos/tipos";
    }

    // GET /tipos-documento/nuevo: formulario vacio (RF-08)
    @GetMapping("/tipos-documento/nuevo")
    public String nuevoTipo(Model model) {
        model.addAttribute("tipo", new TipoDocumento());
        return "documentos/tipo-form";
    }

    // GET /tipos-documento/{id}/editar: formulario con los datos actuales (RF-08)
    @GetMapping("/tipos-documento/{id}/editar")
    public String editarTipo(@PathVariable Long id, Model model) {
        model.addAttribute("tipo", service.obtenerTipo(id));
        return "documentos/tipo-form";
    }

    // POST /tipos-documento/guardar: crea o modifica el tipo (RF-08)
    @PostMapping("/tipos-documento/guardar")
    public String guardarTipo(@ModelAttribute("tipo") TipoDocumento form, Model model, RedirectAttributes ra) {
        try {
            service.guardarTipo(form);
            ra.addFlashAttribute("ok", "Tipo documental guardado.");
            return "redirect:/tipos-documento";
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            return "documentos/tipo-form";
        }
    }

    // POST /tipos-documento/{id}/estado: activa o desactiva el tipo (RF-08)
    @PostMapping("/tipos-documento/{id}/estado")
    public String estadoTipo(@PathVariable Long id, RedirectAttributes ra) {
        service.cambiarEstadoTipo(id);
        ra.addFlashAttribute("ok", "Estado del tipo documental actualizado.");
        return "redirect:/tipos-documento";
    }

    // RF-07: tipo de archivo seguro al descargar
    /**
     * El tipo de contenido se deduce de la extension (ya validada al subir) y no del que envio el navegador,
     * para que un archivo no pueda servirse como HTML o script. Solo PDF e imagenes se muestran en linea.
     */
    static ResponseEntity<Resource> respuesta(Resource r, String nombre, String contentTypeIgnorado) {
        MediaType tipo = tipoPorExtension(nombre);
        // PDF e imagenes se abren en el navegador; el resto se descarga
        boolean enLinea = tipo.equals(MediaType.APPLICATION_PDF) || "image".equals(tipo.getType());
        ContentDisposition disp = (enLinea ? ContentDisposition.inline() : ContentDisposition.attachment())
                .filename(nombre, StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .contentType(tipo)
                .header(HttpHeaders.CONTENT_DISPOSITION, disp.toString())
                .header("X-Content-Type-Options", "nosniff")   // el navegador no adivina el tipo
                .body(r);
    }

    // Tipo MIME segun la extension del archivo (RF-07)
    static MediaType tipoPorExtension(String nombre) {
        String n = nombre == null ? "" : nombre.toLowerCase(java.util.Locale.ROOT);
        String ext = n.contains(".") ? n.substring(n.lastIndexOf('.') + 1) : "";
        return switch (ext) {
            case "pdf" -> MediaType.APPLICATION_PDF;
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            case "doc" -> MediaType.parseMediaType("application/msword");
            case "docx" -> MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            case "xls" -> MediaType.parseMediaType("application/vnd.ms-excel");
            case "xlsx" -> MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            default -> MediaType.APPLICATION_OCTET_STREAM;     // binario generico: se descarga
        };
    }
}
