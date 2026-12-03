package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;                                  // entidades del dominio
import org.springframework.data.jpa.repository.JpaRepository;     // CRUD generico de Spring Data
import java.util.List;

/** Acceso a datos de propuestas y cotizaciones (RF-05). */
public interface PropuestaRepository extends JpaRepository<Propuesta, Long> {

    // Todas las propuestas, las mas nuevas primero
    List<Propuesta> findAllByOrderByIdDesc();

    // Propuestas filtradas por estado
    List<Propuesta> findByEstadoOrderByIdDesc(EstadoPropuesta estado);

    // Propuestas que responden a un requerimiento
    List<Propuesta> findByRequerimientoIdOrderByIdDesc(Long requerimientoId);

    // Cuantas propuestas hay en cierto estado (panel)
    long countByEstado(EstadoPropuesta estado);
}
