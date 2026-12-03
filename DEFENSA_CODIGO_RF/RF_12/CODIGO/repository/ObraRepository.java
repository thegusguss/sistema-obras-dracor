package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;                                  // entidades del dominio
import org.springframework.data.jpa.repository.JpaRepository;     // CRUD generico de Spring Data
import java.util.List;

/** Acceso a datos de las obras o servicios (RF-09, RF-12, RF-18). */
public interface ObraRepository extends JpaRepository<Obra, Long> {

    // Valida que el codigo de obra no se repita al crear
    boolean existsByCodigo(String codigo);

    // Valida que el codigo no se repita al editar (excluye a la propia obra)
    boolean existsByCodigoAndIdNot(String codigo, Long id);

    // Todas las obras, las mas nuevas primero
    List<Obra> findAllByOrderByIdDesc();

    // Obras filtradas por estado
    List<Obra> findByEstadoOrderByIdDesc(EstadoObra estado);

    // Cuantas obras hay en cierto estado (panel)
    long countByEstado(EstadoObra estado);

    // Evita crear dos obras a partir de la misma propuesta
    boolean existsByPropuestaId(Long propuestaId);
}
