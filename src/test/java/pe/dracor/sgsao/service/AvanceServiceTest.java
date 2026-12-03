package pe.dracor.sgsao.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.dracor.sgsao.domain.Actividad;
import pe.dracor.sgsao.domain.AvanceActividad;
import pe.dracor.sgsao.domain.EstadoObra;
import pe.dracor.sgsao.domain.Obra;
import pe.dracor.sgsao.domain.Rol;
import pe.dracor.sgsao.domain.Usuario;
import pe.dracor.sgsao.repository.ActividadRepository;
import pe.dracor.sgsao.repository.AvanceActividadRepository;

/** RF-11, RN-10 y RN-14: registro del avance de una actividad. */
class AvanceServiceTest {

    private UsuarioActual actual;
    private AvanceService service;
    private Actividad actividad;

    @BeforeEach
    void preparar() {
        AvanceActividadRepository avances = mock(AvanceActividadRepository.class);
        when(avances.save(any())).thenAnswer(inv -> inv.getArgument(0));
        ActividadRepository actividades = mock(ActividadRepository.class);
        actual = mock(UsuarioActual.class);
        service = new AvanceService(avances, actividades, mock(ObraService.class), mock(HistorialService.class), actual);

        Usuario supervisor = usuario(10L, Rol.SUPERVISOR);
        Obra obra = new Obra();
        obra.setId(1L);
        obra.setEstado(EstadoObra.EN_EJECUCION);
        actividad = ObraServiceTest.actividad(1, 40);
        actividad.setId(5L);
        actividad.setNombre("Movimiento de tierras");
        actividad.setObra(obra);
        actividad.setResponsable(supervisor);
        when(actividades.findById(5L)).thenReturn(Optional.of(actividad));
        when(actual.get()).thenReturn(supervisor);
    }

    static Usuario usuario(Long id, Rol rol) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setUsername("u" + id);
        u.setRoles(EnumSet.of(rol));
        return u;
    }

    // RF-11: guarda el avance y actualiza el % de la actividad
    @Test
    void registraElAvanceYActualizaLaActividad() {
        AvanceActividad av = service.registrar(5L, 70, LocalDate.now(), "Avance de la semana", null);
        assertEquals(70, av.getPorcentaje());
        assertEquals(70, actividad.getAvance());
    }

    // RN-10: el porcentaje va de 0 a 100
    @Test
    void elPorcentajeDebeEstarEntre0y100() {
        assertThrows(ReglaNegocioException.class, () -> service.registrar(5L, 101, null, "x", null));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(5L, -1, null, "x", null));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(5L, null, null, "x", null));
    }

    // RN-10: si el avance baja, se exige el motivo
    @Test
    void unRetrocesoExigeElMotivo() {
        assertThrows(ReglaNegocioException.class, () -> service.registrar(5L, 30, null, null, null));
        AvanceActividad av = service.registrar(5L, 30, null, null, "Se rehizo el tramo observado");
        assertEquals("Se rehizo el tramo observado", av.getMotivoRetroceso());
    }

    // RN-09: el avance no puede tener fecha futura
    @Test
    void laFechaDelAvanceNoPuedeSerFutura() {
        assertThrows(ReglaNegocioException.class,
                () -> service.registrar(5L, 50, LocalDate.now().plusDays(1), null, null));
    }

    // RN-20: obra cerrada o paralizada no admite avances
    @Test
    void noSeRegistranAvancesEnUnaObraCerradaOParalizada() {
        actividad.getObra().setEstado(EstadoObra.CERRADA);
        assertThrows(ReglaNegocioException.class, () -> service.registrar(5L, 50, null, null, null));
        actividad.getObra().setEstado(EstadoObra.PARALIZADA);
        assertThrows(ReglaNegocioException.class, () -> service.registrar(5L, 50, null, null, null));
    }

    // RF-11: el supervisor solo registra sus actividades
    @Test
    void unSupervisorSoloRegistraAvancesDeSusActividades() {
        when(actual.get()).thenReturn(usuario(11L, Rol.SUPERVISOR));
        assertThrows(ReglaNegocioException.class, () -> service.registrar(5L, 50, null, null, null));
    }

    // RF-11: el jefe de proyecto registra cualquier actividad
    @Test
    void elJefeDeProyectoRegistraAvancesDeCualquierActividad() {
        when(actual.get()).thenReturn(usuario(12L, Rol.JEFE_PROYECTO));
        assertEquals(50, service.registrar(5L, 50, null, null, null).getPorcentaje());
    }
}
