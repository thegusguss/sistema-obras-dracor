package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;                                  // entidades del dominio
import org.springframework.data.jpa.repository.JpaRepository;     // CRUD generico de Spring Data
import java.util.List;
import java.util.Optional;

/** Acceso a datos de los tipos documentales (RF-08). */
public interface TipoDocumentoRepository extends JpaRepository<TipoDocumento, Long> {

    // Todos los tipos ordenados por nombre
    List<TipoDocumento> findAllByOrderByNombreAsc();

    // Solo tipos activos, para los combos al subir documentos
    List<TipoDocumento> findByActivoTrueOrderByNombreAsc();

    // Tipos obligatorios y activos (se exigen antes de ciertas acciones)
    List<TipoDocumento> findByObligatorioTrueAndActivoTrue();

    // Valida nombre unico al crear (sin importar mayusculas)
    boolean existsByNombreIgnoreCase(String nombre);

    // Valida nombre unico al editar (excluye al propio tipo)
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    // Tipo marcado como "acta de conformidad" (se usa en el cierre de obra)
    Optional<TipoDocumento> findFirstByConformidadTrueAndActivoTrue();
}
