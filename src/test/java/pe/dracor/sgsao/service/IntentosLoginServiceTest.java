package pe.dracor.sgsao.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import pe.dracor.sgsao.domain.Usuario;
import pe.dracor.sgsao.repository.UsuarioRepository;

/** RF-01 y RNF-05: bloqueo temporal tras 5 intentos fallidos. */
class IntentosLoginServiceTest {

    // RF-01: al 5.o intento fallido la cuenta se bloquea
    @Test
    void bloqueaLaCuentaAlQuintoIntentoFallido() {
        UsuarioRepository repo = mock(UsuarioRepository.class);
        Usuario u = new Usuario();
        u.setUsername("jefe");
        when(repo.findByUsername("jefe")).thenReturn(Optional.of(u));
        IntentosLoginService service = new IntentosLoginService(repo, 5, 10);

        for (int i = 1; i <= 4; i++) {
            assertFalse(service.registrarFallo("jefe"), "intento " + i);
        }
        assertTrue(service.registrarFallo("jefe"));
        assertNotNull(u.getBloqueadoHasta());

        service.registrarExito("jefe");
        assertNull(u.getBloqueadoHasta());
    }

    // RF-01: un usuario que no existe no rompe el login
    @Test
    void unUsuarioInexistenteNoProvocaErrores() {
        IntentosLoginService service = new IntentosLoginService(mock(UsuarioRepository.class), 5, 10);
        assertFalse(service.registrarFallo("nadie"));
        assertFalse(service.registrarFallo(null));
    }
}
