package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;                                  // entidades del dominio
import org.springframework.data.jpa.repository.JpaRepository;     // CRUD generico de Spring Data
import java.util.List;

/** Acceso a las respuestas y observaciones del cliente sobre una propuesta (RF-06). */
public interface RespuestaPropuestaRepository extends JpaRepository<RespuestaPropuesta, Long> {

    // Respuestas de una propuesta, las mas recientes primero
    List<RespuestaPropuesta> findByPropuestaIdOrderByFechaDescIdDesc(Long propuestaId);
}
