package pe.dracor.sgsao.web;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.dracor.sgsao.domain.Actividad;
import pe.dracor.sgsao.service.ActividadService;
import pe.dracor.sgsao.service.AvanceService;
import pe.dracor.sgsao.service.ReglaNegocioException;

/** RF-11: registro del avance de actividades. */
@Controller
@RequestMapping("/avances")                    // todas las rutas empiezan con /avances
public class AvanceController {

    private final AvanceService service;           // reglas para registrar avances
    private final ActividadService actividades;    // para obtener la actividad

    // Spring inyecta los servicios por constructor
    public AvanceController(AvanceService service, ActividadService actividades) {
        this.service = service;
        this.actividades = actividades;
    }

    // GET /avances/actividad/{id}: formulario de avance con el historial previo (RF-11)
    @GetMapping("/actividad/{id}")
    public String formulario(@PathVariable Long id, Model model) {
        Actividad a = actividades.obtener(id);
        model.addAttribute("actividad", a);                        // actividad a actualizar
        model.addAttribute("avances", service.deActividad(id));    // avances anteriores
        model.addAttribute("hoy", LocalDate.now());                // fecha por defecto
        return "avances/form";
    }

    // POST /avances/actividad/{id}: guarda el nuevo porcentaje de avance (RF-11)
    @PostMapping("/actividad/{id}")
    public String registrar(@PathVariable Long id, @RequestParam(required = false) Integer porcentaje,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                            @RequestParam(required = false) String observacion,
                            @RequestParam(required = false) String motivoRetroceso,
                            Model model, RedirectAttributes ra) {
        Actividad a = actividades.obtener(id);
        try {
            // Valida reglas (rango, fecha, retroceso) y recalcula el avance de la obra
            service.registrar(id, porcentaje, fecha, observacion, motivoRetroceso);
            ra.addFlashAttribute("ok", "Avance registrado correctamente.");
            return "redirect:/obras/" + a.getObra().getId();       // vuelve a la obra
        } catch (ReglaNegocioException e) {
            // Si falla, vuelve a mostrar el formulario con el error
            model.addAttribute("error", e.getMessage());
            model.addAttribute("actividad", a);
            model.addAttribute("avances", service.deActividad(id));
            model.addAttribute("hoy", LocalDate.now());
            return "avances/form";
        }
    }
}
