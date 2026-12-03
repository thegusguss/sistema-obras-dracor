package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;                                  // entidades del dominio
import org.springframework.data.jpa.repository.JpaRepository;     // CRUD generico de Spring Data
import java.util.List;

/** Acceso a datos de los avances registrados en cada actividad (RF-11). */
public interface AvanceActividadRepository extends JpaRepository<AvanceActividad, Long> {

    // Historial de avances de una actividad, del mas reciente al mas antiguo
    List<AvanceActividad> findByActividadIdOrderByFechaRegistroDescIdDesc(Long actividadId);
}
