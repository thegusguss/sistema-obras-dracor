package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PropuestaRepository extends JpaRepository<Propuesta, Long> {

    List<Propuesta> findAllByOrderByIdDesc();
    List<Propuesta> findByEstadoOrderByIdDesc(EstadoPropuesta estado);
    List<Propuesta> findByRequerimientoIdOrderByIdDesc(Long requerimientoId);
    long countByEstado(EstadoPropuesta estado);
}
