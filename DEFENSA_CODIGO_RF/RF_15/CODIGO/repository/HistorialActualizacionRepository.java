package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;                                  // entidades del dominio
import org.springframework.data.jpa.repository.JpaRepository;     // CRUD generico de Spring Data
import java.util.List;

/** Acceso al historial de actualizaciones o auditoria (RF-15). */
public interface HistorialActualizacionRepository extends JpaRepository<HistorialActualizacion, Long> {

    // Historial de una obra, del mas reciente al mas antiguo
    List<HistorialActualizacion> findByObraIdOrderByFechaHoraDescIdDesc(Long obraId);

    // Ultimos 200 cambios de todo el sistema
    List<HistorialActualizacion> findTop200ByOrderByFechaHoraDescIdDesc();

    // Ultimos 200 cambios filtrados por tipo de entidad (Obra, Cliente, etc.)
    List<HistorialActualizacion> findTop200ByEntidadOrderByFechaHoraDescIdDesc(String entidad);
}
