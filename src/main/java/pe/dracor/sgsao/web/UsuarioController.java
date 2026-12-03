package pe.dracor.sgsao.web;

import java.util.HashSet;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.dracor.sgsao.domain.Rol;
import pe.dracor.sgsao.domain.Usuario;
import pe.dracor.sgsao.service.ReglaNegocioException;
import pe.dracor.sgsao.service.UsuarioService;

/** RF-02: usuarios y perfiles (solo Administrador, ver SecurityConfig). */
@Controller
@RequestMapping("/usuarios")                   // todas las rutas empiezan con /usuarios
public class UsuarioController {

    // Servicio con las reglas de usuarios
    private final UsuarioService service;

    // Spring inyecta el servicio por constructor
    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // GET /usuarios: lista de usuarios (RF-02)
    @GetMapping
    public String lista(Model model) {
        model.addAttribute("usuarios", service.listar());
        return "usuarios/lista";
    }

    // GET /usuarios/nuevo: formulario vacio sin perfiles marcados (RF-02)
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Usuario u = new Usuario();
        u.setRoles(new HashSet<>());
        return formulario(model, u);
    }

    // GET /usuarios/{id}/editar: formulario con los datos del usuario (RF-02)
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        return formulario(model, service.obtener(id));
    }

    // POST /usuarios/guardar: crea o actualiza; "clave" solo si se cambia (RF-02)
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("usuario") Usuario form, @RequestParam(required = false) String clave,
                          Model model, RedirectAttributes ra) {
        try {
            Usuario u = service.guardar(form, clave, form.getRoles());     // valida, cifra y guarda
            ra.addFlashAttribute("ok", "Usuario «" + u.getUsername() + "» guardado correctamente.");
            return "redirect:/usuarios";
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, form);                                // conserva lo escrito
        }
    }

    // POST /usuarios/{id}/estado: activa o desactiva el usuario (RF-02)
    @PostMapping("/{id}/estado")
    public String estado(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.cambiarEstado(id);
            ra.addFlashAttribute("ok", "Estado del usuario actualizado.");
        } catch (ReglaNegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());     // p. ej. desactivarse a si mismo
        }
        return "redirect:/usuarios";
    }

    // Prepara los datos comunes del formulario de usuario (RF-02)
    private String formulario(Model model, Usuario u) {
        model.addAttribute("usuario", u);
        model.addAttribute("todosRoles", Rol.values());        // casillas de perfiles
        return "usuarios/form";
    }
}
