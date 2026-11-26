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

    private final EvidenciaRepository repo;
    private final ObraRepository obras;
    private final ActividadRepository actividades;
    private final IncidenciaRepository incidencias;
    private final AlmacenArchivos almacen;
    private final HistorialService historial;
    private final UsuarioActual actual;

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

    @Transactional(readOnly = true)
    public List<Evidencia> deObra(Long obraId) {
        return repo.findByObraIdOrderByIdDesc(obraId);
    }

    @Transactional(readOnly = true)
    public List<Evidencia> deActividad(Long actividadId) {
        return repo.findByActividadIdOrderByIdDesc(actividadId);
    }

    @Transactional(readOnly = true)
    public Evidencia obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new ReglaNegocioException("La evidencia no existe."));
    }

    @Transactional
    public Evidencia subir(Long obraId, Long actividadId, Long incidenciaId, String descripcion, MultipartFile archivo) {
        Obra obra = obras.findById(obraId).orElseThrow(() -> new ReglaNegocioException("La obra no existe."));
        if (obra.getEstado() == EstadoObra.CERRADA) {
            throw new ReglaNegocioException("La obra está cerrada: no se pueden adjuntar evidencias.");
        }
        Actividad act = null;
        Incidencia inc = null;
        if (actividadId != null) {
            act = actividades.findById(actividadId).orElseThrow(() -> new ReglaNegocioException("La actividad no existe."));
            if (!act.getObra().getId().equals(obraId)) {
                throw new ReglaNegocioException("La actividad no pertenece a la obra.");
            }
        }
        if (incidenciaId != null) {
            inc = incidencias.findById(incidenciaId).orElseThrow(() -> new ReglaNegocioException("La incidencia no existe."));
            if (!inc.getObra().getId().equals(obraId)) {
                throw new ReglaNegocioException("La incidencia no pertenece a la obra.");
            }
        }
        AlmacenArchivos.Guardado g = almacen.guardar(archivo);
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

    /** RN-17: las evidencias no se eliminan; se anulan indicando el motivo. */
    @Transactional
    public void anular(Long id, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("Indique el motivo de la anulación.");
        }
        Evidencia e = obtener(id);
        if (e.isAnulada()) {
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

    public Resource recurso(Evidencia e) {
        return almacen.cargar(e.getArchivoGuardado());
    }
}
