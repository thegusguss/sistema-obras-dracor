package pe.dracor.sgsao.service;

import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.dracor.sgsao.repository.UsuarioRepository;

/** RNF-05: bloqueo temporal despues de varios intentos fallidos de ingreso. */
@Service
public class IntentosLoginService {

    private final UsuarioRepository usuarios;  // para actualizar contador y bloqueo
    private final int maxIntentos;             // intentos permitidos (por defecto 5)
    private final int minutosBloqueo;          // minutos de bloqueo (por defecto 10)

    // Lee los limites desde application.properties
    public IntentosLoginService(UsuarioRepository usuarios,
                                @Value("${dracor.seguridad.max-intentos:5}") int maxIntentos,
                                @Value("${dracor.seguridad.minutos-bloqueo:10}") int minutosBloqueo) {
        this.usuarios = usuarios;
        this.maxIntentos = maxIntentos;
        this.minutosBloqueo = minutosBloqueo;
    }

    /** Devuelve true si, con este intento, el usuario queda bloqueado. (RF-01) */
    @Transactional
    public boolean registrarFallo(String username) {
        if (username == null) {
            return false;                                      // nada que contar
        }
        return usuarios.findByUsername(username).map(u -> {
            u.setIntentosFallidos(u.getIntentosFallidos() + 1);    // suma un fallo
            if (u.getIntentosFallidos() >= maxIntentos) {          // llego al limite
                // Bloquea hasta ahora + minutos configurados
                u.setBloqueadoHasta(LocalDateTime.now().plusMinutes(minutosBloqueo));
                u.setIntentosFallidos(0);                          // reinicia el contador
                usuarios.save(u);
                return true;                                       // quedo bloqueado
            }
            usuarios.save(u);
            return false;                                          // aun puede intentar
        }).orElse(false);                                          // usuario inexistente
    }

    // Login correcto: limpia el contador y quita cualquier bloqueo (RF-01)
    @Transactional
    public void registrarExito(String username) {
        usuarios.findByUsername(username).ifPresent(u -> {
            u.setIntentosFallidos(0);
            u.setBloqueadoHasta(null);
            usuarios.save(u);
        });
    }
}
