package pe.dracor.sgsao.repository;

import pe.dracor.sgsao.domain.*;                                  // entidades del dominio
import org.springframework.data.jpa.repository.JpaRepository;     // CRUD generico de Spring Data
import java.util.List;
import java.util.Optional;

/** Acceso a datos de los usuarios del sistema (RF-01, RF-02). */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Busca un usuario por su nombre de ingreso (login)
    Optional<Usuario> findByUsername(String username);

    // Valida usuario unico al crear
    boolean existsByUsername(String username);

    // Valida usuario unico al editar (excluye al propio usuario)
    boolean existsByUsernameAndIdNot(String username, Long id);

    // Todos los usuarios ordenados por apellidos y nombres
    List<Usuario> findAllByOrderByApellidosAscNombresAsc();

    // Solo usuarios activos, para asignar responsables
    List<Usuario> findByActivoTrueOrderByApellidosAscNombresAsc();
}
