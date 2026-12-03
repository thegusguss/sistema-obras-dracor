package pe.dracor.sgsao.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.dracor.sgsao.service.HistorialService;

/** RF-15: historial de actualizaciones (quien cambio que y cuando). */
@Controller
@RequestMapping("/auditoria")                  // todas las rutas empiezan con /auditoria
public class AuditoriaController {

    // Servicio que consulta el historial
    private final HistorialService service;

    // Spring inyecta el servicio por constructor
    public AuditoriaController(HistorialService service) {
        this.service = service;
    }

    // GET /auditoria?entidad=...: ultimos cambios, opcionalmente filtrados (RF-15)
    @GetMapping
    public String historial(@RequestParam(required = false) String entidad, Model model) {
        model.addAttribute("registros", service.ultimos(entidad));  // filas del historial
        model.addAttribute("entidad", entidad);                     // filtro elegido
        return "auditoria";                                         // templates/auditoria.html
    }
}
