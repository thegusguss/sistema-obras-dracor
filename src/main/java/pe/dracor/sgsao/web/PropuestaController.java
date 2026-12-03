package pe.dracor.sgsao.web;

import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.dracor.sgsao.domain.EstadoPropuesta;
import pe.dracor.sgsao.domain.Propuesta;
import pe.dracor.sgsao.domain.Requerimiento;
import pe.dracor.sgsao.domain.TipoRespuesta;
import pe.dracor.sgsao.service.DocumentoService;
import pe.dracor.sgsao.service.PropuestaService;
import pe.dracor.sgsao.service.ReglaNegocioException;
import pe.dracor.sgsao.service.RequerimientoService;

/** RF-05 y RF-06: propuestas, cotizaciones, respuestas y observaciones. */
@Controller
@RequestMapping("/propuestas")                 // todas las rutas empiezan con /propuestas
public class PropuestaController {

    private final PropuestaService service;            // reglas de propuestas
    private final RequerimientoService requerimientos; // requerimiento de origen
    private final DocumentoService documentos;         // documentos de la propuesta

    // Spring inyecta los servicios por constructor
    public PropuestaController(PropuestaService service, RequerimientoService requerimientos,
                               DocumentoService documentos) {
        this.service = service;
        this.requerimientos = requerimientos;
        this.documentos = documentos;
    }

    // GET /propuestas?estado=...: lista con filtro opcional por estado (RF-05)
    @GetMapping
    public String lista(@RequestParam(required = false) EstadoPropuesta estado, Model model) {
        model.addAttribute("propuestas", service.listar(estado));
        model.addAttribute("estado", estado);                      // filtro elegido
        model.addAttribute("estados", EstadoPropuesta.values());   // opciones del filtro
        return "propuestas/lista";
    }

    // GET /propuestas/nueva?requerimientoId=..: formulario (puede venir del requerimiento) (RF-05)
    @GetMapping("/nueva")
    public String nueva(@RequestParam(required = false) Long requerimientoId, Model model) {
        Propuesta p = new Propuesta();
        if (requerimientoId != null) {
            p.setRequerimiento(requerimientos.obtener(requerimientoId));   // preselecciona
        }
        return formulario(model, p);
    }

    // GET /propuestas/{id}: detalle con respuestas, documentos y acciones posibles (RF-05, RF-06)
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        Propuesta p = service.obtener(id);
        model.addAttribute("p", p);
        model.addAttribute("respuestas", service.respuestasDe(id));            // RF-06
        model.addAttribute("documentos", documentos.dePropuesta(id));
        model.addAttribute("tipos", documentos.tiposActivos());
        model.addAttribute("faltantes", documentos.obligatoriosFaltantes(id)); // docs pendientes
        model.addAttribute("siguientes", service.siguientesEstados(p));        // botones de estado
        model.addAttribute("tiposRespuesta", TipoRespuesta.values());
        model.addAttribute("hoy", LocalDate.now());
        return "propuestas/detalle";
    }

    // GET /propuestas/{id}/editar: formulario con los datos actuales (RF-05)
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        return formulario(model, service.obtener(id));
    }

    // POST /propuestas/guardar: crea o modifica y abre el detalle (RF-05)
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("propuesta") Propuesta form, Model model, RedirectAttributes ra) {
        try {
            Propuesta p = service.guardar(form);
            ra.addFlashAttribute("ok", "Propuesta " + p.getCodigo() + " guardada correctamente.");
            return "redirect:/propuestas/" + p.getId();
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, form);
        }
    }

    // POST /propuestas/{id}/estado: cambia el estado (enviar, aceptar, rechazar...) (RF-05)
    @PostMapping("/{id}/estado")
    public String estado(@PathVariable Long id, @RequestParam EstadoPropuesta nuevo, RedirectAttributes ra) {
        try {
            service.cambiarEstado(id, nuevo);                      // valida la transicion
            ra.addFlashAttribute("ok", "La propuesta pasó a «" + nuevo.getEtiqueta() + "».");
        } catch (ReglaNegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/propuestas/" + id;
    }

    // POST /propuestas/{id}/respuesta: registra respuesta u observacion del cliente (RF-06)
    @PostMapping("/{id}/respuesta")
    public String respuesta(@PathVariable Long id, @RequestParam TipoRespuesta tipo,
                            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate fecha,
                            @RequestParam(required = false) String detalle, RedirectAttributes ra) {
        try {
            service.registrarRespuesta(id, tipo, fecha, detalle);
            ra.addFlashAttribute("ok", "Respuesta registrada.");
        } catch (ReglaNegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/propuestas/" + id;
    }

    // Prepara los datos comunes del formulario (RF-05)
    private String formulario(Model model, Propuesta p) {
        model.addAttribute("propuesta", p);
        model.addAttribute("requerimientos", requerimientos.listar());     // combo de requerimientos
        return "propuestas/form";
    }
}
