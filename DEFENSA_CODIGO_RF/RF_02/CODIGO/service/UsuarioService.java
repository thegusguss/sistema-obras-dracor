package pe.dracor.sgsao.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.dracor.sgsao.domain.Rol;
import pe.dracor.sgsao.domain.Usuario;
import pe.dracor.sgsao.repository.UsuarioRepository;

/** RF-02: gestion de usuarios y perfiles (RN-02, RN-03, RN-04, RN-05). */
@Service
public class UsuarioService {

    private final UsuarioRepository repo;      // tabla de usuarios
    private final PasswordEncoder encoder;     // cifra las claves con BCrypt
    private final HistorialService historial;  // auditoria
    private final UsuarioActual actual;        // administrador que hace el cambio

    // Spring inyecta las dependencias por constructor
    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder, HistorialService historial, UsuarioActual actual) {
        this.repo = repo;
        this.encoder = encoder;
        this.historial = historial;
        this.actual = actual;
    }

    // Todos los usuarios (RF-02)
    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repo.findAllByOrderByApellidosAscNombresAsc();
    }

    // Usuarios activos (para asignar responsables) (RF-02)
    @Transactional(readOnly = true)
    public List<Usuario> activos() {
        return repo.findByActivoTrueOrderByApellidosAscNombresAsc();
    }

    // Busca un usuario por id o lanza error si no existe (RF-02)
    @Transactional(readOnly = true)
    public Usuario obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new ReglaNegocioException("El usuario no existe."));
    }

    /** Crea o modifica un usuario; la clave solo se cambia si se escribe una nueva. (RF-02) */
    @Transactional
    public Usuario guardar(Usuario form, String passwordPlano, Set<Rol> roles) {
        boolean nuevo = form.getId() == null;                              // sin id = nuevo
        String username = form.getUsername() == null ? "" : form.getUsername().trim();

        // --- Validaciones de datos ---
        if (blank(form.getNombres()) || blank(form.getApellidos())) {
            throw new ReglaNegocioException("Ingrese los nombres y apellidos del usuario.");
        }
        if (username.length() < 4) {
            throw new ReglaNegocioException("El nombre de usuario debe tener al menos 4 caracteres.");
        }
        if (!blank(form.getDni()) && !form.getDni().trim().matches("\\d{8}")) {   // DNI opcional
            throw new ReglaNegocioException("El DNI debe tener exactamente 8 dígitos.");
        }
        if (roles == null || roles.isEmpty()) {                            // RN-04: minimo un perfil
            throw new ReglaNegocioException("Asigne al menos un perfil al usuario.");
        }
        // RN-02: nombre de usuario unico
        boolean duplicado = nuevo ? repo.existsByUsername(username) : repo.existsByUsernameAndIdNot(username, form.getId());
        if (duplicado) {
            throw new ReglaNegocioException("Ya existe un usuario con el nombre «" + username + "».");
        }
        // --- Validaciones de contrasena ---
        boolean cambiaClave = !blank(passwordPlano);                       // se escribio una clave
        if (nuevo && !cambiaClave) {
            throw new ReglaNegocioException("Ingrese una contraseña para el nuevo usuario.");
        }
        if (cambiaClave && passwordPlano.length() < 8) {
            throw new ReglaNegocioException("La contraseña debe tener al menos 8 caracteres.");
        }
        Usuario u = nuevo ? new Usuario() : obtener(form.getId());
        // Un administrador no puede quitarse su propio perfil (evita quedarse sin admin)
        Usuario yo = actual.get();
        if (!nuevo && yo != null && yo.getId().equals(u.getId()) && u.tieneRol(Rol.ADMINISTRADOR)
                && !roles.contains(Rol.ADMINISTRADOR)) {
            throw new ReglaNegocioException("No puede quitarse a sí mismo el perfil de Administrador.");
        }

        // --- Copia los datos a la entidad ---
        u.setNombres(form.getNombres().trim());
        u.setApellidos(form.getApellidos().trim());
        u.setDni(blank(form.getDni()) ? null : form.getDni().trim());
        u.setUsername(username);
        u.setRoles(new HashSet<>(roles));
        if (nuevo) {
            u.setActivo(true);                                 // nuevo usuario inicia activo
        }
        if (cambiaClave) {
            u.setPassword(encoder.encode(passwordPlano));      // RNF-03: guarda solo el hash
        }
        u = repo.save(u);
        historial.registrar("Usuario", u.getId(), null, nuevo ? "CREACION" : "MODIFICACION",
                (nuevo ? "Se creó el usuario " : "Se modificó el usuario ") + u.getUsername() + " con perfiles: " + u.getRolesTexto());
        return u;
    }

    // RN-03: los usuarios no se eliminan, se activan o desactivan (RF-02)
    @Transactional
    public void cambiarEstado(Long id) {
        Usuario u = obtener(id);
        Usuario yo = actual.get();
        if (yo != null && yo.getId().equals(u.getId())) {          // no puede desactivarse a si mismo
            throw new ReglaNegocioException("No puede desactivar su propio usuario.");
        }
        u.setActivo(!u.isActivo());                                // invierte el estado
        if (u.isActivo()) {
            // Al reactivar se limpia cualquier bloqueo previo
            u.setBloqueadoHasta(null);
            u.setIntentosFallidos(0);
        }
        repo.save(u);
        historial.registrar("Usuario", u.getId(), null, "MODIFICACION",
                "El usuario " + u.getUsername() + (u.isActivo() ? " fue activado." : " fue desactivado."));
    }

    // true si el texto es null o solo tiene espacios (RF-02)
    private boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
