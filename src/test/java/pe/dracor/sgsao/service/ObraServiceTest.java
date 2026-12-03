package pe.dracor.sgsao.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.dracor.sgsao.domain.Actividad;
import pe.dracor.sgsao.domain.EstadoObra;
import pe.dracor.sgsao.domain.Obra;
import pe.dracor.sgsao.repository.ActividadRepository;
import pe.dracor.sgsao.repository.ClienteRepository;
import pe.dracor.sgsao.repository.IncidenciaRepository;
import pe.dracor.sgsao.repository.ObraRepository;
import pe.dracor.sgsao.repository.PropuestaRepository;
import pe.dracor.sgsao.repository.UsuarioRepository;

/** RF-12, RN-11, RN-15 y RN-16: avance ponderado, estados y cierre de la obra. */
class ObraServiceTest {

    private ObraRepository obras;
    private ActividadRepository actividades;
    private DocumentoService documentos;
    private ObraService service;

    @BeforeEach
    void preparar() {
        obras = mock(ObraRepository.class);
        actividades = mock(ActividadRepository.class);
        documentos = mock(DocumentoService.class);
        service = new ObraService(obras, actividades, mock(IncidenciaRepository.class), mock(ClienteRepository.class),
                mock(PropuestaRepository.class), mock(UsuarioRepository.class), documentos, mock(HistorialService.class));
    }

    static Actividad actividad(int peso, int avance) {
        Actividad a = new Actividad();
        a.setPeso(peso);
        a.setAvance(avance);
        a.setFechaInicio(LocalDate.now().minusDays(10));
        a.setFechaFin(LocalDate.now().plusDays(10));
        return a;
    }

    private Obra obra(EstadoObra estado, boolean requiereConformidad) {
        Obra o = new Obra();
        o.setId(1L);
        o.setCodigo("OB-TEST-001");
        o.setEstado(estado);
        o.setFechaInicio(LocalDate.now().minusDays(30));
        o.setFechaFin(LocalDate.now().plusDays(30));
        o.setRequiereConformidad(requiereConformidad);
        when(obras.findById(1L)).thenReturn(Optional.of(o));
        return o;
    }

    // RF-12 / RN-11: promedio ponderado por el peso
    @Test
    void elAvanceEsElPromedioPonderadoPorElPeso() {
        // (1*100 + 3*50 + 1*0) / 5 = 50
        assertEquals(50.0, service.promedio(List.of(actividad(1, 100), actividad(3, 50), actividad(1, 0))));
    }

    // RF-12: sin actividades el avance es 0 %
    @Test
    void unaObraSinActividadesTieneAvanceCero() {
        assertEquals(0.0, service.promedio(List.of()));
    }

    // RN-11: el avance se redondea a un decimal
    @Test
    void elAvanceSeRedondeaAUnDecimal() {
        // (33 + 34 + 34) / 3 = 33.666...
        assertEquals(33.7, service.promedio(List.of(actividad(1, 33), actividad(1, 34), actividad(1, 34))));
    }

    // RN-15: no se permite un cambio de estado invalido
    @Test
    void noSePermiteUnaTransicionDeEstadoInvalida() {
        obra(EstadoObra.PLANIFICADA, false);
        assertThrows(ReglaNegocioException.class, () -> service.cambiarEstado(1L, EstadoObra.FINALIZADA));
    }

    // RF-17 / RN-16: no cierra con actividades pendientes
    @Test
    void noSeCierraUnaObraConActividadesPendientes() {
        obra(EstadoObra.EN_EJECUCION, false);
        when(actividades.findByObraIdOrderByFechaInicioAscIdAsc(1L)).thenReturn(List.of(actividad(1, 60)));
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> service.cerrar(1L, LocalDate.now(), null));
        assertTrue(e.getMessage().contains("sin terminar"));
    }

    // RF-17 / RN-16: no cierra sin acta de conformidad
    @Test
    void noSeCierraSinElDocumentoDeConformidadExigido() {
        obra(EstadoObra.FINALIZADA, true);
        when(actividades.findByObraIdOrderByFechaInicioAscIdAsc(1L)).thenReturn(List.of(actividad(1, 100)));
        when(documentos.tieneConformidad(1L)).thenReturn(false);
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> service.cerrar(1L, LocalDate.now(), null));
        assertTrue(e.getMessage().contains("conformidad"));
    }

    // RF-17: cierra cuando cumple todos los requisitos
    @Test
    void seCierraLaObraCuandoCumpleLosRequisitos() {
        Obra o = obra(EstadoObra.FINALIZADA, true);
        when(actividades.findByObraIdOrderByFechaInicioAscIdAsc(1L)).thenReturn(List.of(actividad(1, 100)));
        when(documentos.tieneConformidad(1L)).thenReturn(true);
        service.cerrar(1L, LocalDate.now(), "Conforme");
        assertEquals(EstadoObra.CERRADA, o.getEstado());
    }

    // RN-09: la fecha de termino no puede ser futura
    @Test
    void laFechaDeTerminoNoPuedeSerFutura() {
        obra(EstadoObra.FINALIZADA, false);
        assertThrows(ReglaNegocioException.class, () -> service.cerrar(1L, LocalDate.now().plusDays(1), null));
    }
}
