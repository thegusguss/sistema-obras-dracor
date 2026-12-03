package pe.dracor.sgsao.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pe.dracor.sgsao.service.DashboardService;

/** RF-18: panel de obras (pagina de inicio tras el login). */
@Controller
public class PanelController {

    // Servicio que calcula los indicadores del panel
    private final DashboardService dashboard;

    // Spring inyecta el servicio por constructor
    public PanelController(DashboardService dashboard) {
        this.dashboard = dashboard;
    }

    // GET / o /panel: muestra el resumen de obras, alertas e incidencias (RF-18)
    @GetMapping({"/", "/panel"})
    public String panel(Model model) {
        model.addAttribute("panel", dashboard.resumen());  // datos para la vista
        return "panel";                                    // templates/panel.html
    }
}
