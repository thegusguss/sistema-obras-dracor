package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;                                  // entidades del dominio
import org.springframework.data.jpa.repository.JpaRepository;     // CRUD generico de Spring Data
import java.util.List;

/** Acceso a datos de los documentos cargados (RF-07). */
public interface DocumentoRepository extends JpaRepository<Documento, Long> {

    // Todos los documentos, los mas recientes primero
    List<Documento> findAllByOrderByFechaSubidaDesc();

    // Documentos asociados a un requerimiento
    List<Documento> findByRequerimientoIdOrderByFechaSubidaDesc(Long id);

    // Documentos asociados a una propuesta
    List<Documento> findByPropuestaIdOrderByFechaSubidaDesc(Long id);

    // Documentos asociados a una obra
    List<Documento> findByObraIdOrderByFechaSubidaDesc(Long id);

    // Verifica si la propuesta ya tiene vigente un documento de cierto tipo
    boolean existsByPropuestaIdAndTipoIdAndAnuladoFalse(Long propuestaId, Long tipoId);

    // RF-17: la obra solo se cierra si tiene un acta de conformidad vigente
    boolean existsByObraIdAndTipoConformidadTrueAndAnuladoFalse(Long obraId);
}
