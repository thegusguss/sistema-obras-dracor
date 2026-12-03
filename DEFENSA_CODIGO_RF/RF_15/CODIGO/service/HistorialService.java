package pe.dracor.sgsao.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.dracor.sgsao.domain.HistorialActualizacion;
import pe.dracor.sgsao.repository.HistorialActualizacionRepository;

/** RF-15 y RN-19: registra y consulta el historial de actualizaciones (usuario, fecha y hora). */
@Service
public class HistorialService {

    private final HistorialActualizacionRepository repo;   // tabla del historial
    private final UsuarioActual usuarioActual;             // quien hizo el cambio

    // Spring inyecta las dependencias por constructor
    public HistorialService(HistorialActualizacionRepository repo, UsuarioActual usuarioActual) {
        this.repo = repo;
        this.usuarioActual = usuarioActual;
    }

    /**
     * Guarda un registro de auditoria. (RF-15)
     * Lo llaman los demas servicios cada vez que crean o modifican algo.
     */
    @Transactional
    public void registrar(String entidad, Long entidadId, Long obraId, String accion, String detalle) {
        HistorialActualizacion h = new HistorialActualizacion();
        h.setEntidad(entidad);                     // tipo de registro (Obra, Cliente...)
        h.setEntidadId(entidadId);                 // id del registro afectado
        h.setObraId(obraId);                       // obra relacionada (puede ser null)
        h.setAccion(accion);                       // que se hizo (Registro, Edicion...)
        // Recorta el detalle para que entre en la columna de la BD
        h.setDetalle(detalle != null && detalle.length() > 790 ? detalle.substring(0, 790) : detalle);
        h.setUsuario(usuarioActual.nombre());      // usuario logueado
        h.setFechaHora(LocalDateTime.now());       // fecha y hora del cambio
        repo.save(h);                              // inserta en la BD
    }

    // Historial de una obra concreta (pestana de la obra) (RF-15)
    @Transactional(readOnly = true)
    public List<HistorialActualizacion> deObra(Long obraId) {
        return repo.findByObraIdOrderByFechaHoraDescIdDesc(obraId);
    }

    // Ultimos 200 cambios, con filtro opcional por entidad (RF-15)
    @Transactional(readOnly = true)
    public List<HistorialActualizacion> ultimos(String entidad) {
        if (entidad == null || entidad.isBlank()) {
            return repo.findTop200ByOrderByFechaHoraDescIdDesc();          // sin filtro
        }
        return repo.findTop200ByEntidadOrderByFechaHoraDescIdDesc(entidad); // filtrado
    }
}
