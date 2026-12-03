package pe.dracor.sgsao.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.dracor.sgsao.domain.Actividad;
import pe.dracor.sgsao.domain.EstadoIncidencia;
import pe.dracor.sgsao.domain.EstadoObra;
import pe.dracor.sgsao.domain.EstadoPropuesta;
import pe.dracor.sgsao.domain.Obra;
import pe.dracor.sgsao.domain.OrigenObra;
import pe.dracor.sgsao.domain.Propuesta;
import pe.dracor.sgsao.repository.ActividadRepository;
import pe.dracor.sgsao.repository.ClienteRepository;
import pe.dracor.sgsao.repository.IncidenciaRepository;
import pe.dracor.sgsao.repository.ObraRepository;
import pe.dracor.sgsao.repository.PropuestaRepository;
import pe.dracor.sgsao.repository.UsuarioRepository;

/** RF-09, RF-12 y RF-17: obras o servicios, avance de la obra, cierre y conformidad. */
@Service
public class ObraService {

    // Cambios de estado manuales permitidos desde cada estado
    private static final Map<EstadoObra, Set<EstadoObra>> TRANSICIONES = new EnumMap<>(EstadoObra.class);

    static {
        TRANSICIONES.put(EstadoObra.PLANIFICADA, Set.of(EstadoObra.EN_EJECUCION));
        TRANSICIONES.put(EstadoObra.EN_EJECUCION, Set.of(EstadoObra.PARALIZADA, EstadoObra.FINALIZADA));
        TRANSICIONES.put(EstadoObra.PARALIZADA, Set.of(EstadoObra.EN_EJECUCION));      // reanudar
        TRANSICIONES.put(EstadoObra.FINALIZADA, Set.of(EstadoObra.EN_EJECUCION));      // reabrir
        TRANSICIONES.put(EstadoObra.CERRADA, Set.of());                                // final
    }

    private final ObraRepository repo;                 // tabla de obras
    private final ActividadRepository actividades;     // actividades de la obra
    private final IncidenciaRepository incidencias;    // conteo de incidencias
    private final ClienteRepository clientes;          // cliente de la obra
    private final PropuestaRepository propuestas;      // propuesta de origen
    private final UsuarioRepository usuarios;          // jefe de obra
    private final DocumentoService documentos;         // acta de conformidad
    private final HistorialService historial;          // auditoria

    // Spring inyecta las dependencias por constructor
    public ObraService(ObraRepository repo, ActividadRepository actividades, IncidenciaRepository incidencias,
                       ClienteRepository clientes, PropuestaRepository propuestas, UsuarioRepository usuarios,
                       DocumentoService documentos, HistorialService historial) {
        this.repo = repo;
        this.actividades = actividades;
        this.incidencias = incidencias;
        this.clientes = clientes;
        this.propuestas = propuestas;
        this.usuarios = usuarios;
        this.documentos = documentos;
        this.historial = historial;
    }

    // ------------------------------------------------------------------ consultas

    // Busca una obra por id o lanza error si no existe (RF-09)
    @Transactional(readOnly = true)
    public Obra obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new ReglaNegocioException("La obra no existe."));
    }

    // Todas las obras (sin indicadores) (RF-09)
    @Transactional(readOnly = true)
    public List<Obra> todas() {
        return repo.findAllByOrderByIdDesc();
    }

    // Todas las obras con sus indicadores calculados (RF-12, RF-18)
    @Transactional(readOnly = true)
    public List<ObraResumen> resumenes() {
        List<ObraResumen> lista = new ArrayList<>();
        LocalDate hoy = LocalDate.now();
        for (Obra o : repo.findAllByOrderByIdDesc()) {
            lista.add(resumen(o, hoy));
        }
        return lista;
    }

    // Indicadores de una sola obra (RF-12, RF-18)
    @Transactional(readOnly = true)
    public ObraResumen resumen(Long obraId) {
        return resumen(obtener(obraId), LocalDate.now());
    }

    // Calcula avance, terminadas, vencidas e incidencias abiertas de una obra (RF-12, RF-18)
    private ObraResumen resumen(Obra o, LocalDate hoy) {
        List<Actividad> acts = actividades.findByObraIdOrderByFechaInicioAscIdAsc(o.getId());
        int terminadas = 0;
        int vencidas = 0;
        for (Actividad a : acts) {
            if (a.getAvance() >= 100) {
                terminadas++;                                  // al 100 %
            } else if (a.getFechaFin().isBefore(hoy) && !a.isJustificada()) {
                vencidas++;                                    // atrasada y sin justificar
            }
        }
        // RN-15: solo una obra activa con vencidas se considera retrasada
        boolean activa = o.getEstado() == EstadoObra.PLANIFICADA || o.getEstado() == EstadoObra.EN_EJECUCION;
        long abiertas = incidencias.countByObraIdAndEstado(o.getId(), EstadoIncidencia.ABIERTA);
        return new ObraResumen(o, promedio(acts), acts.size(), terminadas, vencidas, abiertas, activa && vencidas > 0);
    }

    /** RF-12 y RN-11: promedio ponderado por el peso de las actividades. */
    public double promedio(List<Actividad> acts) {
        if (acts.isEmpty()) {
            return 0;                                          // sin actividades = 0 %
        }
        double suma = 0;                                       // suma de (peso x avance)
        double pesos = 0;                                      // suma de pesos
        for (Actividad a : acts) {
            int peso = Math.max(a.getPeso(), 1);               // peso minimo 1
            suma += (double) peso * a.getAvance();
            pesos += peso;
        }
        return Math.round(suma / pesos * 10.0) / 10.0;         // redondea a 1 decimal
    }

    // Avance ponderado de una obra (RF-12)
    @Transactional(readOnly = true)
    public double calcularAvance(Long obraId) {
        return promedio(actividades.findByObraIdOrderByFechaInicioAscIdAsc(obraId));
    }

    // Propone el siguiente codigo libre con formato OB-AÑO-001 (RF-09)
    @Transactional(readOnly = true)
    public String sugerirCodigo() {
        int anio = LocalDate.now().getYear();
        long n = repo.count() + 1;
        String codigo = String.format("OB-%d-%03d", anio, n);
        while (repo.existsByCodigo(codigo)) {                  // si ya existe, prueba el siguiente
            n++;
            codigo = String.format("OB-%d-%03d", anio, n);
        }
        return codigo;
    }

    // Estados a los que puede pasar manualmente (para los botones) (RF-09)
    @Transactional(readOnly = true)
    public Set<EstadoObra> siguientesEstados(Obra o) {
        return TRANSICIONES.get(o.getEstado());
    }

    // ------------------------------------------------------------------ RF-09

    /** Crea o modifica una obra validando su origen (RN-07), fechas y codigo unico. (RF-09) */
    @Transactional
    public Obra guardar(Obra form) {
        boolean nuevo = form.getId() == null;                          // sin id = nueva
        String codigo = form.getCodigo() == null ? "" : form.getCodigo().trim();

        // --- Validaciones basicas ---
        if (codigo.isEmpty()) {
            throw new ReglaNegocioException("Ingrese el código de la obra.");
        }
        if (form.getNombre() == null || form.getNombre().isBlank()) {
            throw new ReglaNegocioException("Ingrese el nombre de la obra o servicio.");
        }
        if (form.getOrigen() == null) {
            throw new ReglaNegocioException("Seleccione el origen de la obra.");
        }
        if (form.getFechaInicio() == null || form.getFechaFin() == null) {
            throw new ReglaNegocioException("Ingrese las fechas previstas de inicio y fin.");
        }
        if (form.getFechaFin().isBefore(form.getFechaInicio())) {
            throw new ReglaNegocioException("La fecha de fin prevista no puede ser anterior a la de inicio.");
        }
        // Codigo repetido: al editar se excluye la propia obra
        boolean duplicado = nuevo ? repo.existsByCodigo(codigo) : repo.existsByCodigoAndIdNot(codigo, form.getId());
        if (duplicado) {
            throw new ReglaNegocioException("Ya existe una obra con el código " + codigo + ".");
        }
        Obra o = nuevo ? new Obra() : obtener(form.getId());
        if (!nuevo && o.getEstado() == EstadoObra.CERRADA) {            // obra cerrada: solo lectura
            throw new ReglaNegocioException("La obra está cerrada y no se puede modificar.");
        }
        // RN-07: la obra nace de una propuesta aceptada o de una orden de servicio / contrato
        Propuesta propuesta = null;
        if (form.getOrigen() == OrigenObra.PROPUESTA_ACEPTADA) {
            if (form.getPropuesta() == null || form.getPropuesta().getId() == null) {
                throw new ReglaNegocioException("Seleccione la propuesta aceptada que origina la obra.");
            }
            propuesta = propuestas.findById(form.getPropuesta().getId())
                    .orElseThrow(() -> new ReglaNegocioException("La propuesta no existe."));
            if (propuesta.getEstado() != EstadoPropuesta.ACEPTADA) {
                throw new ReglaNegocioException("Solo una propuesta aceptada puede convertirse en obra.");
            }
            // Una propuesta solo origina una obra (al editar se permite la que ya tenia)
            boolean yaUsada = nuevo ? repo.existsByPropuestaId(propuesta.getId())
                    : (o.getPropuesta() == null || !o.getPropuesta().getId().equals(propuesta.getId())) && repo.existsByPropuestaId(propuesta.getId());
            if (yaUsada) {
                throw new ReglaNegocioException("La propuesta " + propuesta.getCodigo() + " ya originó otra obra.");
            }
        } else if (form.getNroOrdenContrato() == null || form.getNroOrdenContrato().isBlank()) {
            // Orden de servicio o contrato: el numero es obligatorio
            throw new ReglaNegocioException("Ingrese el número de la orden de servicio o del contrato.");
        }
        // Cliente: el de la propuesta, o el elegido en el formulario
        Long clienteId = propuesta != null ? propuesta.getRequerimiento().getCliente().getId()
                : (form.getCliente() == null ? null : form.getCliente().getId());
        if (clienteId == null) {
            throw new ReglaNegocioException("Seleccione el cliente.");
        }
        // Al cambiar el plazo, ninguna actividad puede quedar fuera
        if (!nuevo) {
            for (Actividad a : actividades.findByObraIdOrderByFechaInicioAscIdAsc(o.getId())) {
                if (a.getFechaInicio().isBefore(form.getFechaInicio()) || a.getFechaFin().isAfter(form.getFechaFin())) {
                    throw new ReglaNegocioException("La actividad «" + a.getNombre()
                            + "» quedaría fuera del nuevo plazo de la obra. Ajuste primero sus fechas.");
                }
            }
        }

        // --- Copia los datos a la entidad ---
        o.setCodigo(codigo);
        o.setNombre(form.getNombre().trim());
        o.setCliente(clientes.findById(clienteId).orElseThrow(() -> new ReglaNegocioException("El cliente no existe.")));
        o.setPropuesta(propuesta);
        o.setOrigen(form.getOrigen());
        o.setNroOrdenContrato(propuesta != null ? null : form.getNroOrdenContrato().trim());
        o.setUbicacion(form.getUbicacion() == null || form.getUbicacion().isBlank() ? null : form.getUbicacion().trim());
        o.setFechaInicio(form.getFechaInicio());
        o.setFechaFin(form.getFechaFin());
        o.setRequiereConformidad(form.isRequiereConformidad());
        o.setJefe(form.getJefe() != null && form.getJefe().getId() != null
                ? usuarios.findById(form.getJefe().getId()).orElse(null) : null);
        if (nuevo) {
            o.setEstado(EstadoObra.PLANIFICADA);                       // estado inicial
        }
        o = repo.save(o);
        historial.registrar("Obra", o.getId(), o.getId(), nuevo ? "CREACION" : "MODIFICACION",
                (nuevo ? "Se registró la obra " : "Se modificó la obra ") + o.getCodigo() + " - " + o.getNombre());
        return o;
    }

    /** Cambio manual de estado (paralizar, reanudar, finalizar). (RF-09) */
    @Transactional
    public void cambiarEstado(Long id, EstadoObra nuevo) {
        Obra o = obtener(id);
        // La transicion debe estar permitida
        if (nuevo == null || !TRANSICIONES.get(o.getEstado()).contains(nuevo)) {
            throw new ReglaNegocioException("No se puede pasar la obra de «" + o.getEstado().getEtiqueta()
                    + "» a «" + (nuevo == null ? "-" : nuevo.getEtiqueta()) + "».");
        }
        // Para finalizar, todas las actividades deben estar terminadas o justificadas
        if (nuevo == EstadoObra.FINALIZADA) {
            List<String> pend = pendientesDeActividades(o);
            if (!pend.isEmpty()) {
                throw new ReglaNegocioException("No se puede finalizar la obra: " + String.join("; ", pend) + ".");
            }
        }
        EstadoObra anterior = o.getEstado();
        o.setEstado(nuevo);
        repo.save(o);
        historial.registrar("Obra", o.getId(), o.getId(), "CAMBIO_ESTADO",
                "La obra " + o.getCodigo() + " pasó de «" + anterior.getEtiqueta() + "» a «" + nuevo.getEtiqueta() + "».");
    }

    // ------------------------------------------------------------------ RF-17 / RN-16

    // Lista lo que falta para poder cerrar la obra (vacia = se puede cerrar) (RF-17)
    @Transactional(readOnly = true)
    public List<String> pendientesDeCierre(Long obraId) {
        Obra o = obtener(obraId);
        List<String> pend = pendientesDeActividades(o);
        if (o.isRequiereConformidad() && !documentos.tieneConformidad(o.getId())) {
            pend.add("falta adjuntar el documento de conformidad");
        }
        return pend;
    }

    // Revisa que haya actividades y que todas esten terminadas o justificadas (RF-17)
    private List<String> pendientesDeActividades(Obra o) {
        List<String> pend = new ArrayList<>();
        List<Actividad> acts = actividades.findByObraIdOrderByFechaInicioAscIdAsc(o.getId());
        if (acts.isEmpty()) {
            pend.add("la obra no tiene actividades registradas");
        }
        int sin = 0;                                           // actividades pendientes
        for (Actividad a : acts) {
            if (a.getAvance() < 100 && !a.isJustificada()) {
                sin++;
            }
        }
        if (sin > 0) {
            pend.add(sin + " actividad(es) sin terminar ni justificar");
        }
        return pend;
    }

    /** RF-17: cierre formal; luego la obra queda en solo lectura. */
    @Transactional
    public Obra cerrar(Long id, LocalDate fechaTermino, String observacion) {
        Obra o = obtener(id);
        // --- Validaciones ---
        if (o.getEstado() != EstadoObra.FINALIZADA && o.getEstado() != EstadoObra.EN_EJECUCION) {
            throw new ReglaNegocioException("Solo se puede cerrar una obra en ejecución o finalizada.");
        }
        if (fechaTermino == null) {
            throw new ReglaNegocioException("Ingrese la fecha de término de la obra.");
        }
        if (fechaTermino.isBefore(o.getFechaInicio())) {
            throw new ReglaNegocioException("La fecha de término no puede ser anterior al inicio de la obra.");
        }
        if (fechaTermino.isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de término no puede ser futura.");
        }
        List<String> pend = pendientesDeCierre(id);                    // actividades y conformidad
        if (!pend.isEmpty()) {
            throw new ReglaNegocioException("No se puede cerrar la obra: " + String.join("; ", pend) + ".");
        }
        // --- Cierra la obra ---
        o.setEstado(EstadoObra.CERRADA);
        o.setFechaTermino(fechaTermino);
        o.setObservacionCierre(observacion == null || observacion.isBlank() ? null : observacion.trim());
        repo.save(o);
        historial.registrar("Obra", o.getId(), o.getId(), "CIERRE",
                "Se cerró la obra " + o.getCodigo() + " con fecha de término " + fechaTermino + ".");
        return o;
    }

    // ------------------------------------------------------------------ estado automatico

    /** Ajusta el estado de la obra segun el avance de sus actividades. (RF-12) */
    @Transactional
    public void recalcularEstado(Long obraId) {
        Obra o = obtener(obraId);
        List<Actividad> acts = actividades.findByObraIdOrderByFechaInicioAscIdAsc(obraId);
        boolean alguno = false;                                // alguna actividad con avance
        boolean todas = !acts.isEmpty();                       // todas al 100 %
        for (Actividad a : acts) {
            if (a.getAvance() > 0) {
                alguno = true;
            }
            if (a.getAvance() < 100) {
                todas = false;
            }
        }
        EstadoObra anterior = o.getEstado();
        if (anterior == EstadoObra.PLANIFICADA && alguno) {
            o.setEstado(EstadoObra.EN_EJECUCION);              // primer avance: inicia ejecucion
        } else if (anterior == EstadoObra.EN_EJECUCION && todas) {
            o.setEstado(EstadoObra.FINALIZADA);                // todo al 100 %: finalizada
        } else if (anterior == EstadoObra.FINALIZADA && !todas) {
            o.setEstado(EstadoObra.EN_EJECUCION);              // bajo un avance: vuelve a ejecucion
        }
        // Solo guarda y registra si el estado cambio
        if (o.getEstado() != anterior) {
            repo.save(o);
            historial.registrar("Obra", o.getId(), o.getId(), "CAMBIO_ESTADO",
                    "Cambio automático de estado de la obra " + o.getCodigo() + ": «" + anterior.getEtiqueta()
                            + "» a «" + o.getEstado().getEtiqueta() + "».");
        }
    }
}
