package pe.dracor.sgsao.web;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.dracor.sgsao.domain.Incidencia;
import pe.dracor.sgsao.service.IncidenciaService;
import pe.dracor.sgsao.service.ReglaNegocioException;

/** RF-13: incidencias de obra (se registran y resuelven desde el detalle de la obra). */
@Controller
@RequestMapping("/incidencias")                // todas las rutas empiezan con /incidencias
public class IncidenciaController {

    // Servicio con las reglas de negocio de incidencias
    private final IncidenciaService service;

    // Spring inyecta el servicio por constructor
    public IncidenciaController(IncidenciaService service) {
        this.service = service;
    }

    // POST /incidencias/registrar: guarda una nueva incidencia de la obra (RF-13)
    @PostMapping("/registrar")
    public String registrar(@RequestParam Long obraId, @ModelAttribute Incidencia form, RedirectAttributes ra) {
        try {
            service.registrar(obraId, form);                       // valida y guarda
            ra.addFlashAttribute("ok", "Incidencia registrada.");  // mensaje de exito
        } catch (ReglaNegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());         // mensaje de error
        }
        return "redirect:/obras/" + obraId;                        // vuelve al detalle de obra
    }

    // POST /incidencias/{id}/resolver: registra la solucion de una incidencia abierta (RF-13)
    @PostMapping("/{id}/resolver")
    public String resolver(@PathVariable Long id, @RequestParam Long obraId, @RequestParam String solucion,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                           RedirectAttributes ra) {
        try {
            service.resolver(id, solucion, fecha);                 // cambia el estado a RESUELTA
            ra.addFlashAttribute("ok", "Incidencia resuelta.");
        } catch (ReglaNegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/obras/" + obraId;
    }
}
