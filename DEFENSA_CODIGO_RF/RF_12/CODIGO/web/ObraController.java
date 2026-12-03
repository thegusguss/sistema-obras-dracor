package pe.dracor.sgsao.web;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.dracor.sgsao.domain.EstadoObra;
import pe.dracor.sgsao.domain.Obra;
import pe.dracor.sgsao.domain.OrigenObra;
import pe.dracor.sgsao.domain.Rol;
import pe.dracor.sgsao.service.ActividadService;
import pe.dracor.sgsao.service.ClienteService;
import pe.dracor.sgsao.service.DocumentoService;
import pe.dracor.sgsao.service.EvidenciaService;
import pe.dracor.sgsao.service.HistorialService;
import pe.dracor.sgsao.service.IncidenciaService;
import pe.dracor.sgsao.service.ObraService;
import pe.dracor.sgsao.service.PropuestaService;
import pe.dracor.sgsao.service.ReglaNegocioException;
import pe.dracor.sgsao.service.UsuarioService;

/** RF-09, RF-12 y RF-17: obras, detalle de avance y cierre. */
@Controller
@RequestMapping("/obras")                      // todas las rutas empiezan con /obras
public class ObraController {

    private final ObraService service;             // reglas de obras
    private final ClienteService clientes;         // combo de clientes
    private final PropuestaService propuestas;     // propuestas aceptadas
    private final UsuarioService usuarios;         // jefes y responsables
    private final ActividadService actividades;    // pestana de actividades
    private final IncidenciaService incidencias;   // pestana de incidencias
    private final EvidenciaService evidencias;     // pestana de evidencias
    private final DocumentoService documentos;     // pestana de documentos
    private final HistorialService historial;      // pestana de historial

    // Spring inyecta los servicios por constructor
    public ObraController(ObraService service, ClienteService clientes, PropuestaService propuestas,
                          UsuarioService usuarios, ActividadService actividades, IncidenciaService incidencias,
                          EvidenciaService evidencias, DocumentoService documentos, HistorialService historial) {
        this.service = service;
        this.clientes = clientes;
        this.propuestas = propuestas;
        this.usuarios = usuarios;
        this.actividades = actividades;
        this.incidencias = incidencias;
        this.evidencias = evidencias;
        this.documentos = documentos;
        this.historial = historial;
    }

    // GET /obras: lista de obras con su avance (RF-09)
    @GetMapping
    public String lista(Model model) {
        model.addAttribute("obras", service.resumenes());
        return "obras/lista";
    }

    // GET /obras/nueva: formulario con codigo sugerido (RF-09)
    @GetMapping("/nueva")
    public String nueva(Model model) {
        Obra o = new Obra();
        o.setCodigo(service.sugerirCodigo());              // siguiente codigo libre
        o.setOrigen(OrigenObra.PROPUESTA_ACEPTADA);        // origen por defecto
        return formulario(model, o);
    }

    // GET /obras/{id}/editar: formulario con los datos actuales (RF-09)
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        return formulario(model, service.obtener(id));
    }

    // POST /obras/guardar: crea o modifica y abre el detalle (RF-09)
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("obra") Obra form, Model model, RedirectAttributes ra) {
        try {
            Obra o = service.guardar(form);
            ra.addFlashAttribute("ok", "Obra " + o.getCodigo() + " guardada correctamente.");
            return "redirect:/obras/" + o.getId();
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, form);
        }
    }

    // GET /obras/{id}: detalle completo con todas las pestanas (RF-09, RF-12)
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        var resumen = service.resumen(id);                             // obra + indicadores
        Obra o = resumen.getObra();
        model.addAttribute("r", resumen);
        model.addAttribute("obra", o);
        model.addAttribute("actividades", actividades.deObra(id));
        model.addAttribute("incidencias", incidencias.deObra(id));
        model.addAttribute("evidencias", evidencias.deObra(id));
        model.addAttribute("documentos", documentos.deObra(id));
        model.addAttribute("historial", historial.deObra(id));
        model.addAttribute("tipos", documentos.tiposActivos());
        model.addAttribute("siguientes", service.siguientesEstados(o));        // botones de estado
        model.addAttribute("pendientesCierre", service.pendientesDeCierre(id)); // que falta para cerrar
        model.addAttribute("responsables", usuarios.activos());
        model.addAttribute("hoy", LocalDate.now());
        return "obras/detalle";
    }

    // POST /obras/{id}/estado: paraliza, reanuda o finaliza la obra (RF-09)
    @PostMapping("/{id}/estado")
    public String estado(@PathVariable Long id, @RequestParam EstadoObra nuevo, RedirectAttributes ra) {
        try {
            service.cambiarEstado(id, nuevo);
            ra.addFlashAttribute("ok", "La obra pasó a «" + nuevo.getEtiqueta() + "».");
        } catch (ReglaNegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/obras/" + id;
    }

    // POST /obras/{id}/cerrar: cierre formal con conformidad (RF-17)
    @PostMapping("/{id}/cerrar")
    public String cerrar(@PathVariable Long id,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaTermino,
                         @RequestParam(required = false) String observacion, RedirectAttributes ra) {
        try {
            service.cerrar(id, fechaTermino, observacion);
            ra.addFlashAttribute("ok", "La obra fue cerrada formalmente.");
        } catch (ReglaNegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/obras/" + id;
    }

    // Prepara los datos comunes del formulario de obra (RF-09)
    private String formulario(Model model, Obra o) {
        model.addAttribute("obra", o);
        model.addAttribute("clientes", clientes.activos());
        model.addAttribute("propuestas", propuestas.aceptadas());      // solo aceptadas
        // Jefe de obra: solo usuarios con perfil jefe de proyecto o administrador
        model.addAttribute("jefes", usuarios.activos().stream()
                .filter(u -> u.tieneRol(Rol.JEFE_PROYECTO) || u.tieneRol(Rol.ADMINISTRADOR)).toList());
        model.addAttribute("origenes", OrigenObra.values());
        return "obras/form";
    }
}
