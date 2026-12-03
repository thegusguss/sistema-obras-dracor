package pe.dracor.sgsao.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.dracor.sgsao.domain.Actividad;
import pe.dracor.sgsao.domain.AvanceActividad;
import pe.dracor.sgsao.domain.EstadoObra;
import pe.dracor.sgsao.domain.Rol;
import pe.dracor.sgsao.domain.Usuario;
import pe.dracor.sgsao.repository.ActividadRepository;
import pe.dracor.sgsao.repository.AvanceActividadRepository;

/** RF-11: registro del porcentaje de avance de una actividad (RN-10, RN-14). */
@Service
public class AvanceService {

    private final AvanceActividadRepository repo;      // historial de avances
    private final ActividadRepository actividades;     // actividad que avanza
    private final ObraService obraService;             // recalcula el estado de la obra
    private final HistorialService historial;          // auditoria
    private final UsuarioActual actual;                // quien registra

    // Spring inyecta las dependencias por constructor
    public AvanceService(AvanceActividadRepository repo, ActividadRepository actividades,
                         ObraService obraService, HistorialService historial, UsuarioActual actual) {
        this.repo = repo;
        this.actividades = actividades;
        this.obraService = obraService;
        this.historial = historial;
        this.actual = actual;
    }

    // Avances anteriores de una actividad (RF-11)
    @Transactional(readOnly = true)
    public List<AvanceActividad> deActividad(Long actividadId) {
        return repo.findByActividadIdOrderByFechaRegistroDescIdDesc(actividadId);
    }

    /** Valida y guarda un nuevo avance; luego actualiza la actividad y la obra. (RF-11) */
    @Transactional
    public AvanceActividad registrar(Long actividadId, Integer porcentaje, LocalDate fecha,
                                     String observacion, String motivoRetroceso) {
        Actividad a = actividades.findById(actividadId)
                .orElseThrow(() -> new ReglaNegocioException("La actividad no existe."));

        // --- La obra debe estar activa ---
        EstadoObra estadoObra = a.getObra().getEstado();
        if (estadoObra == EstadoObra.CERRADA) {
            throw new ReglaNegocioException("La obra está cerrada: no se pueden registrar avances.");
        }
        if (estadoObra == EstadoObra.PARALIZADA) {
            throw new ReglaNegocioException("La obra está paralizada. Reanúdela para registrar avances.");
        }
        // Perfil Supervisor (SRS, tabla 14): registra el avance solo de las actividades a su cargo
        Usuario yo = actual.get();
        if (yo != null && yo.tieneRol(Rol.SUPERVISOR) && !yo.tieneRol(Rol.ADMINISTRADOR)
                && !yo.tieneRol(Rol.JEFE_PROYECTO)
                && (a.getResponsable() == null || !a.getResponsable().getId().equals(yo.getId()))) {
            throw new ReglaNegocioException("Solo puede registrar el avance de las actividades de las que es responsable.");
        }
        // --- Validacion de fecha y porcentaje ---
        if (fecha != null && fecha.isBefore(a.getFechaInicio())) {
            throw new ReglaNegocioException("La fecha del avance no puede ser anterior al inicio de la actividad ("
                    + a.getFechaInicio() + ").");
        }
        if (porcentaje == null || porcentaje < 0 || porcentaje > 100) {
            throw new ReglaNegocioException("El porcentaje de avance debe ser un número entero entre 0 y 100.");
        }
        LocalDate f = fecha == null ? LocalDate.now() : fecha;     // sin fecha = hoy
        if (f.isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha del avance no puede ser futura.");
        }
        // RN-10: si el avance baja, debe justificarse
        if (porcentaje < a.getAvance() && (motivoRetroceso == null || motivoRetroceso.isBlank())) {
            throw new ReglaNegocioException("El avance disminuye de " + a.getAvance() + " % a " + porcentaje
                    + " %: indique el motivo.");
        }
        // Mismo porcentaje: solo tiene sentido si trae una observacion
        if (porcentaje == a.getAvance() && (observacion == null || observacion.isBlank())) {
            throw new ReglaNegocioException("El porcentaje no cambia. Ingrese una observación o un nuevo porcentaje.");
        }

        // --- Guarda el registro de avance ---
        int anterior = a.getAvance();                          // para el historial
        AvanceActividad av = new AvanceActividad();
        av.setActividad(a);
        av.setPorcentaje(porcentaje);
        av.setFecha(f);
        av.setObservacion(observacion == null || observacion.isBlank() ? null : observacion.trim());
        av.setMotivoRetroceso(porcentaje < anterior ? motivoRetroceso.trim() : null);
        av.setUsuario(yo);
        av = repo.save(av);

        // --- Actualiza el avance actual de la actividad ---
        a.setAvance(porcentaje);
        a.setUltimaActualizacion(LocalDateTime.now());
        actividades.save(a);

        // Historial y recalculo del estado de la obra (planificada / en ejecucion / finalizada)
        historial.registrar("Avance", av.getId(), a.getObra().getId(), "AVANCE",
                "Actividad «" + a.getNombre() + "»: avance de " + anterior + " % a " + porcentaje + " %."
                        + (av.getObservacion() == null ? "" : " " + av.getObservacion()));
        obraService.recalcularEstado(a.getObra().getId());
        return av;
    }
}
