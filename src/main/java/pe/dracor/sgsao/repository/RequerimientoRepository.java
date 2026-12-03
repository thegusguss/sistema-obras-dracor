package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;                                  // entidades del dominio
import org.springframework.data.jpa.repository.JpaRepository;     // CRUD generico de Spring Data
import java.util.List;

/** Acceso a datos de los requerimientos de clientes (RF-04). */
public interface RequerimientoRepository extends JpaRepository<Requerimiento, Long> {

    // Todos los requerimientos, los recibidos mas recientemente primero
    List<Requerimiento> findAllByOrderByFechaRecepcionDescIdDesc();

    // Requerimientos de un cliente
    List<Requerimiento> findByClienteIdOrderByFechaRecepcionDesc(Long clienteId);
}
