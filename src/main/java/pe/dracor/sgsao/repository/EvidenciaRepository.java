package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EvidenciaRepository extends JpaRepository<Evidencia, Long> {

    List<Evidencia> findByObraIdOrderByIdDesc(Long obraId);
    List<Evidencia> findByActividadIdOrderByIdDesc(Long actividadId);
    List<Evidencia> findByIncidenciaIdOrderByIdDesc(Long incidenciaId);
}
