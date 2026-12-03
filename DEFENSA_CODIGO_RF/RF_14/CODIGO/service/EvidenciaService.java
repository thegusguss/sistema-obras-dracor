package pe.dracor.sgsao.service;

import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pe.dracor.sgsao.domain.Actividad;
import pe.dracor.sgsao.domain.EstadoObra;
import pe.dracor.sgsao.domain.Evidencia;
import pe.dracor.sgsao.domain.Incidencia;
import pe.dracor.sgsao.domain.Obra;
import pe.dracor.sgsao.repository.ActividadRepository;
import pe.dracor.sgsao.repository.EvidenciaRepository;
import pe.dracor.sgsao.repository.IncidenciaRepository;
import pe.dracor.sgsao.repository.ObraRepository;

/** RF-14: evidencias (fotografias o archivos) de una obra, actividad o incidencia (RN-17). */
@Service
public class EvidenciaService {

    private final EvidenciaRepository repo;            // tabla de evidencias
    private final ObraRepository obras;                // obra de la evidencia
    private final ActividadRepository actividades;     // actividad opcional
    private final IncidenciaRepository incidencias;    // incidencia opcional
    private final AlmacenArchivos almacen;             // guarda el archivo en disco
    private final HistorialService historial;          // auditoria
    private final UsuarioActual actual;                // quien sube

    // Spring inyecta las dependencias por constructor
    public EvidenciaService(EvidenciaRepository repo, ObraRepository obras, ActividadRepository actividades,
                            IncidenciaRepository incidencias, AlmacenArchivos almacen,
                            HistorialService historial, UsuarioActual actual) {
        this.repo = repo;
        this.obras = obras;
        this.actividades = actividades;
        this.incidencias = incidencias;
        this.almacen = almacen;
        this.historial = historial;
        this.actual = actual;
    }

    // Evidencias de una obra (RF-14)
    @Transactional(readOnly = true)
    public List<Evidencia> deObra(Long obraId) {
        return repo.findByObraIdOrderByIdDesc(obraId);
    }

    // Evidencias de una actividad (RF-14)
    @Transactional(readOnly = true)
    public List<Evidencia> deActividad(Long actividadId) {
        return repo.findByActividadIdOrderByIdDesc(actividadId);
    }

    // Busca una evidencia por id o lanza error si no existe (RF-14)
    @Transactional(readOnly = true)
    public Evidencia obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new ReglaNegocioException("La evidencia no existe."));
    }

    /** RF-14: guarda el archivo y registra la evidencia (obra y, si se indica, actividad o incidencia). */
    @Transactional
    public Evidencia subir(Long obraId, Long actividadId, Long incidenciaId, String descripcion, MultipartFile archivo) {
        Obra obra = obras.findById(obraId).orElseThrow(() -> new ReglaNegocioException("La obra no existe."));
        if (obra.getEstado() == EstadoObra.CERRADA) {                  // obra en solo lectura
            throw new ReglaNegocioException("La obra está cerrada: no se pueden adjuntar evidencias.");
        }
        Actividad act = null;
        Incidencia inc = null;
        // Si se indica actividad, debe existir y ser de la misma obra
        if (actividadId != null) {
            act = actividades.findById(actividadId).orElseThrow(() -> new ReglaNegocioException("La actividad no existe."));
            if (!act.getObra().getId().equals(obraId)) {
                throw new ReglaNegocioException("La actividad no pertenece a la obra.");
            }
        }
        // Si se indica incidencia, debe existir y ser de la misma obra
        if (incidenciaId != null) {
            inc = incidencias.findById(incidenciaId).orElseThrow(() -> new ReglaNegocioException("La incidencia no existe."));
            if (!inc.getObra().getId().equals(obraId)) {
                throw new ReglaNegocioException("La incidencia no pertenece a la obra.");
            }
        }
        // Valida tipo/tamano y copia el archivo a uploads
        AlmacenArchivos.Guardado g = almacen.guardar(archivo);

        // --- Registra la evidencia en la BD ---
        Evidencia e = new Evidencia();
        e.setObra(obra);
        e.setActividad(act);
        e.setIncidencia(inc);
        e.setDescripcion(descripcion == null || descripcion.isBlank() ? null : descripcion.trim());
        e.setArchivoOriginal(g.original);
        e.setArchivoGuardado(g.guardado);
        e.setContentType(g.contentType);
        e.setTamano(g.tamano);
        e.setSubidaPor(actual.get());
        e = repo.save(e);
        historial.registrar("Evidencia", e.getId(), obraId, "CREACION",
                "Se adjuntó la evidencia «" + e.getArchivoOriginal() + "»"
                        + (act != null ? " a la actividad «" + act.getNombre() + "»" : "")
                        + (inc != null ? " a la incidencia #" + inc.getId() : "") + ".");
        return e;
    }

    /** RN-17: las evidencias no se eliminan; se anulan indicando el motivo. (RF-14) */
    @Transactional
    public void anular(Long id, String motivo) {
        if (motivo == null || motivo.isBlank()) {                      // motivo obligatorio
            throw new ReglaNegocioException("Indique el motivo de la anulación.");
        }
        Evidencia e = obtener(id);
        if (e.isAnulada()) {                                           // no se anula dos veces
            throw new ReglaNegocioException("La evidencia ya está anulada.");
        }
        if (e.getObra().getEstado() == EstadoObra.CERRADA) {
            throw new ReglaNegocioException("La obra está cerrada: sus evidencias no se pueden anular.");
        }
        e.setAnulada(true);
        e.setMotivoAnulacion(motivo.trim());
        repo.save(e);
        historial.registrar("Evidencia", e.getId(), e.getObra().getId(), "ANULACION",
                "Se anuló la evidencia «" + e.getArchivoOriginal() + "». Motivo: " + e.getMotivoAnulacion());
    }

    // Archivo fisico de la evidencia (para verlo o descargarlo) (RF-14)
    public Resource recurso(Evidencia e) {
        return almacen.cargar(e.getArchivoGuardado());
    }
}
