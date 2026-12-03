package pe.dracor.sgsao.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pe.dracor.sgsao.service.AlertaService;

/** RF-16: alertas de actividades vencidas y por vencer. */
@Controller
@RequestMapping("/alertas")                    // todas las rutas empiezan con /alertas
public class AlertaController {

    // Servicio que identifica las actividades atrasadas
    private final AlertaService service;

    // Spring inyecta el servicio por constructor
    public AlertaController(AlertaService service) {
        this.service = service;
    }

    // GET /alertas: lista de vencidas y por vencer (RF-16)
    @GetMapping
    public String alertas(Model model) {
        model.addAttribute("vencidas", service.vencidas());    // ya pasaron su fecha fin
        model.addAttribute("porVencer", service.porVencer());  // vencen en pocos dias
        model.addAttribute("dias", service.getDiasPrevios());  // dias de anticipacion
        return "alertas";                                      // templates/alertas.html
    }
}
