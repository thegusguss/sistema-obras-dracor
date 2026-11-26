package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentoRepository extends JpaRepository<Documento, Long> {

    List<Documento> findAllByOrderByFechaSubidaDesc();
    List<Documento> findByRequerimientoIdOrderByFechaSubidaDesc(Long id);
    List<Documento> findByPropuestaIdOrderByFechaSubidaDesc(Long id);
    List<Documento> findByObraIdOrderByFechaSubidaDesc(Long id);
    boolean existsByPropuestaIdAndTipoIdAndAnuladoFalse(Long propuestaId, Long tipoId);
    boolean existsByObraIdAndTipoConformidadTrueAndAnuladoFalse(Long obraId);
}
