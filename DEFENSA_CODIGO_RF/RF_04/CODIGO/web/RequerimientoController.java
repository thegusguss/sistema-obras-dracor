package pe.dracor.sgsao.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import pe.dracor.sgsao.domain.OrigenRequerimiento;
import pe.dracor.sgsao.domain.Requerimiento;
import pe.dracor.sgsao.service.ClienteService;
import pe.dracor.sgsao.service.DocumentoService;
import pe.dracor.sgsao.service.PropuestaService;
import pe.dracor.sgsao.service.ReglaNegocioException;
import pe.dracor.sgsao.service.RequerimientoService;

/** RF-04: requerimientos de clientes. */
@Controller
@RequestMapping("/requerimientos")             // todas las rutas empiezan con /requerimientos
public class RequerimientoController {

    private final RequerimientoService service;    // reglas de requerimientos
    private final ClienteService clientes;         // combo de clientes
    private final PropuestaService propuestas;     // propuestas del requerimiento
    private final DocumentoService documentos;     // documentos adjuntos

    // Spring inyecta los servicios por constructor
    public RequerimientoController(RequerimientoService service, ClienteService clientes,
                                   PropuestaService propuestas, DocumentoService documentos) {
        this.service = service;
        this.clientes = clientes;
        this.propuestas = propuestas;
        this.documentos = documentos;
    }

    // GET /requerimientos: lista de requerimientos (RF-04)
    @GetMapping
    public String lista(Model model) {
        model.addAttribute("requerimientos", service.listar());
        return "requerimientos/lista";
    }

    // GET /requerimientos/nuevo: formulario con fecha de recepcion = hoy (RF-04)
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Requerimiento r = new Requerimiento();
        r.setFechaRecepcion(LocalDate.now());
        return formulario(model, r);
    }

    // GET /requerimientos/{id}: detalle con sus propuestas y documentos (RF-04)
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("req", service.obtener(id));
        model.addAttribute("propuestas", propuestas.porRequerimiento(id));
        model.addAttribute("documentos", documentos.deRequerimiento(id));
        model.addAttribute("tipos", documentos.tiposActivos());        // para subir documentos
        return "requerimientos/detalle";
    }

    // GET /requerimientos/{id}/editar: formulario con los datos actuales (RF-04)
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        return formulario(model, service.obtener(id));
    }

    // POST /requerimientos/guardar: crea o modifica y abre el detalle (RF-04)
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("requerimiento") Requerimiento form, Model model, RedirectAttributes ra) {
        try {
            Requerimiento r = service.guardar(form);
            ra.addFlashAttribute("ok", "Requerimiento guardado correctamente.");
            return "redirect:/requerimientos/" + r.getId();
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, form);                            // conserva lo escrito
        }
    }

    // Prepara los datos comunes del formulario (RF-04)
    private String formulario(Model model, Requerimiento r) {
        model.addAttribute("requerimiento", r);
        model.addAttribute("clientes", clientes.activos());            // solo clientes activos
        model.addAttribute("origenes", OrigenRequerimiento.values());  // opciones de origen
        return "requerimientos/form";
    }
}
