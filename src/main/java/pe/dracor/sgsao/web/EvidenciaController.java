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

/** RF-14: evidencias de avance. */
@Controller
@RequestMapping("/evidencias")
public class EvidenciaController {

    private final EvidenciaService service;

    public EvidenciaController(EvidenciaService service) {
        this.service = service;
    }

    @PostMapping("/subir")
    public String subir(@RequestParam Long obraId, @RequestParam(required = false) Long actividadId,
                        @RequestParam(required = false) Long incidenciaId,
                        @RequestParam(required = false) String descripcion,
                        @RequestParam("archivo") MultipartFile archivo, RedirectAttributes ra) {
        try {
            service.subir(obraId, actividadId, incidenciaId, descripcion, archivo);
            ra.addFlashAttribute("ok", "Evidencia cargada correctamente.");
        } catch (ReglaNegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/obras/" + obraId;
    }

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

    @GetMapping("/{id}/ver")
    public ResponseEntity<Resource> ver(@PathVariable Long id) {
        Evidencia e = service.obtener(id);
        return DocumentoController.respuesta(service.recurso(e), e.getArchivoOriginal(), e.getContentType());
    }
}
