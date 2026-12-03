package pe.dracor.sgsao.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.dracor.sgsao.domain.Requerimiento;
import pe.dracor.sgsao.repository.ClienteRepository;
import pe.dracor.sgsao.repository.RequerimientoRepository;

/** RF-04: registro de requerimientos de clientes y entidades. */
@Service
public class RequerimientoService {

    private final RequerimientoRepository repo;    // tabla de requerimientos
    private final ClienteRepository clientes;      // para validar el cliente elegido
    private final HistorialService historial;      // auditoria de cambios
    private final UsuarioActual actual;            // usuario que registra

    // Spring inyecta las dependencias por constructor
    public RequerimientoService(RequerimientoRepository repo, ClienteRepository clientes,
                                HistorialService historial, UsuarioActual actual) {
        this.repo = repo;
        this.clientes = clientes;
        this.historial = historial;
        this.actual = actual;
    }

    // Lista todos los requerimientos (los mas recientes primero) (RF-04)
    @Transactional(readOnly = true)
    public List<Requerimiento> listar() {
        return repo.findAllByOrderByFechaRecepcionDescIdDesc();
    }

    // Busca un requerimiento por id o lanza error si no existe (RF-04)
    @Transactional(readOnly = true)
    public Requerimiento obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new ReglaNegocioException("El requerimiento no existe."));
    }

    /** Crea o modifica un requerimiento despues de validar sus datos. (RF-04) */
    @Transactional
    public Requerimiento guardar(Requerimiento form) {
        boolean nuevo = form.getId() == null;          // sin id = registro nuevo

        // --- Validaciones de campos obligatorios ---
        if (form.getCliente() == null || form.getCliente().getId() == null) {
            throw new ReglaNegocioException("Seleccione el cliente o la entidad.");
        }
        if (form.getDescripcion() == null || form.getDescripcion().isBlank()) {
            throw new ReglaNegocioException("Ingrese la descripción del requerimiento.");
        }
        if (form.getOrigen() == null) {
            throw new ReglaNegocioException("Seleccione el origen del requerimiento.");
        }
        if (form.getFechaRecepcion() == null) {
            throw new ReglaNegocioException("Ingrese la fecha de recepción.");
        }
        // La fecha limite no puede ser antes de la recepcion
        if (form.getFechaLimite() != null && form.getFechaLimite().isBefore(form.getFechaRecepcion())) {
            throw new ReglaNegocioException("La fecha límite no puede ser anterior a la fecha de recepción.");
        }

        // --- Copia los datos del formulario a la entidad ---
        Requerimiento r = nuevo ? new Requerimiento() : obtener(form.getId());
        r.setCliente(clientes.findById(form.getCliente().getId())
                .orElseThrow(() -> new ReglaNegocioException("El cliente seleccionado no existe.")));
        r.setDescripcion(form.getDescripcion().trim());    // quita espacios sobrantes
        r.setOrigen(form.getOrigen());
        r.setFechaRecepcion(form.getFechaRecepcion());
        r.setFechaLimite(form.getFechaLimite());
        if (nuevo) {
            r.setRegistradoPor(actual.get());              // solo se fija al crear
        }
        r = repo.save(r);                                  // inserta o actualiza

        // Deja constancia en el historial con el codigo REQ-0001
        historial.registrar("Requerimiento", r.getId(), null, nuevo ? "CREACION" : "MODIFICACION",
                (nuevo ? "Se registró el requerimiento " : "Se modificó el requerimiento ") + String.format("REQ-%04d", r.getId())
                        + " del cliente " + r.getCliente().getRazonSocial());
        return r;
    }
}
