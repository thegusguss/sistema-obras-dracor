package pe.dracor.sgsao.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * RF-01: muestra la pantalla de ingreso y la de acceso denegado.
 * El proceso de login lo realiza Spring Security (ver SecurityConfig).
 */
@Controller
public class LoginController {

    // GET /login: formulario de usuario y contrasena (RF-01)
    @GetMapping("/login")
    public String login() {
        return "login";                    // plantilla templates/login.html
    }

    // GET /acceso-denegado: el perfil no tiene permiso para la pagina (RF-01)
    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";          // plantilla templates/acceso-denegado.html
    }
}
