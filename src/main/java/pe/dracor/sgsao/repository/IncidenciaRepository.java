package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;                                  // entidades del dominio
import org.springframework.data.jpa.repository.JpaRepository;     // CRUD generico de Spring Data
import java.util.List;

/** Acceso a datos de las incidencias de obra (RF-13). */
public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {

    // Incidencias de una obra, las mas nuevas primero
    List<Incidencia> findByObraIdOrderByIdDesc(Long obraId);

    // Cuantas incidencias de una obra estan en cierto estado
    long countByObraIdAndEstado(Long obraId, EstadoIncidencia estado);

    // Cuantas incidencias hay en cierto estado en todo el sistema (panel)
    long countByEstado(EstadoIncidencia estado);
}
