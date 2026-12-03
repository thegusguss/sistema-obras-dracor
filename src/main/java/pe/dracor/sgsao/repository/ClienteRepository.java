package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;                                  // entidades del dominio
import org.springframework.data.jpa.repository.JpaRepository;     // CRUD generico de Spring Data
import java.util.List;

/** Acceso a datos de clientes y entidades (RF-03). */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    // Valida que el RUC no se repita al crear un cliente
    boolean existsByRuc(String ruc);

    // Valida que el RUC no se repita al editar (excluye al propio cliente)
    boolean existsByRucAndIdNot(String ruc, Long id);

    // Todos los clientes ordenados alfabeticamente
    List<Cliente> findAllByOrderByRazonSocialAsc();

    // Solo clientes activos, para los combos de seleccion
    List<Cliente> findByActivoTrueOrderByRazonSocialAsc();

    // Buscador: coincidencia parcial por razon social o por RUC
    List<Cliente> findByRazonSocialContainingIgnoreCaseOrRucContainingOrderByRazonSocialAsc(String razonSocial, String ruc);
}
