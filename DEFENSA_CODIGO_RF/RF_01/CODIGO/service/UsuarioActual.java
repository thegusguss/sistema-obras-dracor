package pe.dracor.sgsao.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import pe.dracor.sgsao.domain.Usuario;
import pe.dracor.sgsao.repository.UsuarioRepository;

/** Entrega el usuario que tiene la sesion iniciada. */
@Component
public class UsuarioActual {

    // Repositorio para buscar al usuario por su nombre de ingreso
    private final UsuarioRepository usuarios;

    // Spring inyecta el repositorio por constructor
    public UsuarioActual(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    // Devuelve el usuario logueado, o null si nadie inicio sesion (RF-01)
    public Usuario get() {
        // Spring Security guarda la autenticacion de la peticion actual
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // Sin sesion o sesion anonima: no hay usuario
        if (auth == null || auth.getName() == null || "anonymousUser".equals(auth.getName())) {
            return null;
        }
        return usuarios.findByUsername(auth.getName()).orElse(null);   // busca en la BD
    }

    // Nombre de usuario para el historial; "sistema" si fue un proceso automatico (RF-01)
    public String nombre() {
        Usuario u = get();
        return u == null ? "sistema" : u.getUsername();
    }
}
