package pe.dracor.sgsao.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.dracor.sgsao.domain.EstadoIncidencia;
import pe.dracor.sgsao.domain.EstadoObra;
import pe.dracor.sgsao.domain.Incidencia;
import pe.dracor.sgsao.domain.Obra;
import pe.dracor.sgsao.repository.IncidenciaRepository;
import pe.dracor.sgsao.repository.ObraRepository;
import pe.dracor.sgsao.repository.UsuarioRepository;

/** RF-13: incidencias de una obra (RN-18). */
@Service
public class IncidenciaService {

    private final IncidenciaRepository repo;       // tabla de incidencias
    private final ObraRepository obras;            // obra afectada
    private final UsuarioRepository usuarios;      // responsable de atenderla
    private final HistorialService historial;      // auditoria
    private final UsuarioActual actual;            // quien registra

    // Spring inyecta las dependencias por constructor
    public IncidenciaService(IncidenciaRepository repo, ObraRepository obras, UsuarioRepository usuarios,
                             HistorialService historial, UsuarioActual actual) {
        this.repo = repo;
        this.obras = obras;
        this.usuarios = usuarios;
        this.historial = historial;
        this.actual = actual;
    }

    // Incidencias de una obra (RF-13)
    @Transactional(readOnly = true)
    public List<Incidencia> deObra(Long obraId) {
        return repo.findByObraIdOrderByIdDesc(obraId);
    }

    // Busca una incidencia por id o lanza error si no existe (RF-13)
    @Transactional(readOnly = true)
    public Incidencia obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new ReglaNegocioException("La incidencia no existe."));
    }

    /** Registra una nueva incidencia en estado ABIERTA. (RF-13) */
    @Transactional
    public Incidencia registrar(Long obraId, Incidencia form) {
        Obra obra = obras.findById(obraId).orElseThrow(() -> new ReglaNegocioException("La obra no existe."));

        // --- Validaciones ---
        if (obra.getEstado() == EstadoObra.CERRADA) {                  // obra en solo lectura
            throw new ReglaNegocioException("La obra está cerrada: no se pueden registrar incidencias.");
        }
        if (form.getTipo() == null) {
            throw new ReglaNegocioException("Seleccione el tipo de incidencia.");
        }
        if (form.getDescripcion() == null || form.getDescripcion().isBlank()) {
            throw new ReglaNegocioException("Describa la incidencia.");
        }
        if (form.getFecha() != null && form.getFecha().isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de la incidencia no puede ser futura.");
        }

        // --- Arma y guarda la incidencia ---
        Incidencia i = new Incidencia();
        i.setObra(obra);
        i.setTipo(form.getTipo());
        i.setDescripcion(form.getDescripcion().trim());
        i.setFecha(form.getFecha() == null ? LocalDate.now() : form.getFecha());   // sin fecha = hoy
        // Responsable opcional: solo si se eligio uno valido
        i.setResponsable(form.getResponsable() != null && form.getResponsable().getId() != null
                ? usuarios.findById(form.getResponsable().getId()).orElse(null) : null);
        i.setEstado(EstadoIncidencia.ABIERTA);                         // siempre inicia abierta
        i.setRegistradoPor(actual.get());
        i = repo.save(i);
        historial.registrar("Incidencia", i.getId(), obra.getId(), "CREACION",
                "Se registró una incidencia de tipo " + i.getTipo().getEtiqueta() + ": " + i.getDescripcion());
        return i;
    }

    /** Marca la incidencia como RESUELTA con su solucion y fecha. (RF-13) */
    @Transactional
    public void resolver(Long id, String solucion, LocalDate fecha) {
        Incidencia i = obtener(id);

        // --- Validaciones ---
        if (i.getObra().getEstado() == EstadoObra.CERRADA) {
            throw new ReglaNegocioException("La obra está cerrada: no se pueden modificar sus incidencias.");
        }
        if (i.getEstado() == EstadoIncidencia.RESUELTA) {              // no se resuelve dos veces
            throw new ReglaNegocioException("La incidencia ya está resuelta.");
        }
        if (solucion == null || solucion.isBlank()) {
            throw new ReglaNegocioException("Describa cómo se resolvió la incidencia.");
        }
        LocalDate f = fecha == null ? LocalDate.now() : fecha;
        if (f.isBefore(i.getFecha())) {                                // no antes de ocurrir
            throw new ReglaNegocioException("La fecha de resolución no puede ser anterior a la de la incidencia.");
        }
        if (f.isAfter(LocalDate.now())) {                              // ni en el futuro
            throw new ReglaNegocioException("La fecha de resolución no puede ser futura.");
        }

        // --- Cambia el estado y guarda ---
        i.setEstado(EstadoIncidencia.RESUELTA);
        i.setSolucion(solucion.trim());
        i.setFechaResolucion(f);
        repo.save(i);
        historial.registrar("Incidencia", i.getId(), i.getObra().getId(), "MODIFICACION",
                "Se marcó como resuelta la incidencia #" + i.getId() + ": " + i.getSolucion());
    }
}
