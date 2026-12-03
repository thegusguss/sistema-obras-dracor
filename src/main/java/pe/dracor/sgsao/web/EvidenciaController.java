package pe.dracor.sgsao.web;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.dracor.sgsao.domain.Evidencia;
import pe.dracor.sgsao.service.EvidenciaService;
import pe.dracor.sgsao.service.ReglaNegocioException;

/** RF-14: evidencias de avance (fotos o archivos de la obra). */
@Controller
@RequestMapping("/evidencias")                 // todas las rutas empiezan con /evidencias
public class EvidenciaController {

    // Servicio con las reglas de evidencias
    private final EvidenciaService service;

    // Spring inyecta el servicio por constructor
    public EvidenciaController(EvidenciaService service) {
        this.service = service;
    }

    // POST /evidencias/subir: carga un archivo ligado a obra, actividad o incidencia (RF-14)
    @PostMapping("/subir")
    public String subir(@RequestParam Long obraId, @RequestParam(required = false) Long actividadId,
                        @RequestParam(required = false) Long incidenciaId,
                        @RequestParam(required = false) String descripcion,
                        @RequestParam("archivo") MultipartFile archivo, RedirectAttributes ra) {
        try {
            service.subir(obraId, actividadId, incidenciaId, descripcion, archivo);  // guarda archivo y registro
            ra.addFlashAttribute("ok", "Evidencia cargada correctamente.");
        } catch (ReglaNegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/obras/" + obraId;
    }

    // POST /evidencias/{id}/anular: las evidencias no se borran, se anulan con motivo (RF-14)
    @PostMapping("/{id}/anular")
    public String anular(@PathVariable Long id, @RequestParam Long obraId, @RequestParam String motivo,
                         RedirectAttributes ra) {
        try {
            service.anular(id, motivo);
            ra.addFlashAttribute("ok", "Evidencia anulada. Queda registrada en el historial.");
        } catch (ReglaNegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/obras/" + obraId;
    }

    // GET /evidencias/{id}/ver: muestra o descarga el archivo de forma segura (RF-14)
    @GetMapping("/{id}/ver")
    public ResponseEntity<Resource> ver(@PathVariable Long id) {
        Evidencia e = service.obtener(id);
        // Reutiliza la respuesta segura de DocumentoController (tipo por extension + nosniff)
        return DocumentoController.respuesta(service.recurso(e), e.getArchivoOriginal(), e.getContentType());
    }
}
