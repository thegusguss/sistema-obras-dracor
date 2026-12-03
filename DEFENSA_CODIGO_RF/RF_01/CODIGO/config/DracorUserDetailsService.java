package pe.dracor.sgsao.config;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pe.dracor.sgsao.domain.Rol;
import pe.dracor.sgsao.domain.Usuario;
import pe.dracor.sgsao.repository.UsuarioRepository;

/** Carga el usuario de la base de datos para el inicio de sesion (RF-01, RN-06). */
@Service
public class DracorUserDetailsService implements UserDetailsService {

    // Repositorio de usuarios
    private final UsuarioRepository usuarios;

    // Spring inyecta el repositorio por constructor
    public DracorUserDetailsService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    /**
     * Spring Security llama a este metodo al iniciar sesion. (RF-01)
     * Devuelve los datos del usuario: clave cifrada, estado y perfiles.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Busca el usuario; si no existe, el login falla
        Usuario u = usuarios.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        // Convierte cada perfil en una autoridad "ROLE_..."
        List<GrantedAuthority> autoridades = new ArrayList<>();
        for (Rol r : u.getRoles()) {
            autoridades.add(new SimpleGrantedAuthority("ROLE_" + r.name()));
        }
        // Esta bloqueado si tiene una fecha de bloqueo aun no cumplida (5 intentos fallidos)
        boolean bloqueado = u.getBloqueadoHasta() != null && u.getBloqueadoHasta().isAfter(LocalDateTime.now());
        // Arma el objeto que Spring Security usa para validar la sesion
        return User.withUsername(u.getUsername())
                .password(u.getPassword())         // clave cifrada con BCrypt
                .disabled(!u.isActivo())           // usuario desactivado no ingresa
                .accountLocked(bloqueado)          // bloqueo temporal
                .authorities(autoridades)          // perfiles del usuario
                .build();
    }
}
