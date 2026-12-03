package pe.dracor.sgsao.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.dracor.sgsao.domain.Cliente;
import pe.dracor.sgsao.domain.TipoCliente;
import pe.dracor.sgsao.service.ClienteService;
import pe.dracor.sgsao.service.ReglaNegocioException;

/** RF-03: clientes y entidades. */
@Controller
@RequestMapping("/clientes")                   // todas las rutas empiezan con /clientes
public class ClienteController {

    // Servicio con las reglas de clientes
    private final ClienteService service;

    // Spring inyecta el servicio por constructor
    public ClienteController(ClienteService service) {
        this.service = service;
    }

    // GET /clientes?q=...: lista con buscador por razon social o RUC (RF-03)
    @GetMapping
    public String lista(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("clientes", service.listar(q));
        model.addAttribute("q", q);                        // texto buscado
        return "clientes/lista";
    }

    // GET /clientes/nuevo: formulario vacio (por defecto entidad publica) (RF-03)
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Cliente c = new Cliente();
        c.setTipo(TipoCliente.ENTIDAD_PUBLICA);
        return formulario(model, c);
    }

    // GET /clientes/{id}/editar: formulario con los datos del cliente (RF-03)
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        return formulario(model, service.obtener(id));
    }

    // POST /clientes/guardar: crea o actualiza el cliente (RF-03)
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("cliente") Cliente form, Model model, RedirectAttributes ra) {
        try {
            Cliente c = service.guardar(form);             // valida y guarda
            ra.addFlashAttribute("ok", "Cliente «" + c.getRazonSocial() + "» guardado correctamente.");
            return "redirect:/clientes";
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());   // muestra el error
            return formulario(model, form);                // conserva lo escrito
        }
    }

    // POST /clientes/{id}/estado: activa o desactiva el cliente (RF-03)
    @PostMapping("/{id}/estado")
    public String estado(@PathVariable Long id, RedirectAttributes ra) {
        service.cambiarEstado(id);
        ra.addFlashAttribute("ok", "Estado del cliente actualizado.");
        return "redirect:/clientes";
    }

    // Prepara los datos comunes del formulario de cliente (RF-03)
    private String formulario(Model model, Cliente c) {
        model.addAttribute("cliente", c);
        model.addAttribute("tipos", TipoCliente.values());     // opciones del combo
        return "clientes/form";
    }
}
