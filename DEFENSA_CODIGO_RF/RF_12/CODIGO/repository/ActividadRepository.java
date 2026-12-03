package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;                                  // entidades del dominio
import org.springframework.data.jpa.repository.JpaRepository;     // CRUD generico de Spring Data
import java.util.List;
import org.springframework.data.jpa.repository.Query;             // consultas JPQL propias
import org.springframework.data.repository.query.Param;           // parametros con nombre
import java.time.LocalDate;

/**
 * Acceso a datos de las actividades de una obra (RF-10, RF-11, RF-16).
 * Spring Data genera la implementacion a partir del nombre de cada metodo.
 */
public interface ActividadRepository extends JpaRepository<Actividad, Long> {

    // Actividades de una obra ordenadas por fecha de inicio (cronograma)
    List<Actividad> findByObraIdOrderByFechaInicioAscIdAsc(Long obraId);

    // Cuantas actividades tiene una obra
    long countByObraId(Long obraId);

    // RF-16: vencidas = fecha fin pasada, sin terminar, sin justificar y obra activa
    @Query("select a from Actividad a where a.fechaFin < :hoy and a.avance < 100 and a.justificada = false and a.obra.estado in (pe.dracor.sgsao.domain.EstadoObra.PLANIFICADA, pe.dracor.sgsao.domain.EstadoObra.EN_EJECUCION) order by a.fechaFin asc")
    List<Actividad> findVencidas(@Param("hoy") LocalDate hoy);

    // RF-16: por vencer = vence entre hoy y la fecha limite, sin terminar y obra activa
    @Query("select a from Actividad a where a.fechaFin >= :hoy and a.fechaFin <= :limite and a.avance < 100 and a.obra.estado in (pe.dracor.sgsao.domain.EstadoObra.PLANIFICADA, pe.dracor.sgsao.domain.EstadoObra.EN_EJECUCION) order by a.fechaFin asc")
    List<Actividad> findPorVencer(@Param("hoy") LocalDate hoy, @Param("limite") LocalDate limite);
}
