package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;                                  // entidades del dominio
import org.springframework.data.jpa.repository.JpaRepository;     // CRUD generico de Spring Data
import java.util.List;

/** Acceso a datos de las evidencias (fotos y archivos) de obra (RF-14). */
public interface EvidenciaRepository extends JpaRepository<Evidencia, Long> {

    // Evidencias de una obra, las mas nuevas primero
    List<Evidencia> findByObraIdOrderByIdDesc(Long obraId);

    // Evidencias de una actividad
    List<Evidencia> findByActividadIdOrderByIdDesc(Long actividadId);

    // Evidencias de una incidencia
    List<Evidencia> findByIncidenciaIdOrderByIdDesc(Long incidenciaId);
}
