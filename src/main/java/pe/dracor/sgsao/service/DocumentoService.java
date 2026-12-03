package pe.dracor.sgsao.service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pe.dracor.sgsao.domain.Documento;
import pe.dracor.sgsao.domain.EstadoObra;
import pe.dracor.sgsao.domain.Obra;
import pe.dracor.sgsao.domain.TipoDocumento;
import pe.dracor.sgsao.repository.DocumentoRepository;
import pe.dracor.sgsao.repository.ObraRepository;
import pe.dracor.sgsao.repository.PropuestaRepository;
import pe.dracor.sgsao.repository.RequerimientoRepository;
import pe.dracor.sgsao.repository.TipoDocumentoRepository;

/** RF-07 y RF-08: documentos adjuntos y catalogo de tipos documentales. */
@Service
public class DocumentoService {

    private final DocumentoRepository repo;                // tabla de documentos
    private final TipoDocumentoRepository tipos;           // catalogo de tipos
    private final RequerimientoRepository requerimientos;  // asociacion a requerimiento
    private final PropuestaRepository propuestas;          // asociacion a propuesta
    private final ObraRepository obras;                    // asociacion a obra
    private final AlmacenArchivos almacen;                 // guarda el archivo en disco
    private final HistorialService historial;              // auditoria
    private final UsuarioActual actual;                    // quien sube

    // Spring inyecta las dependencias por constructor
    public DocumentoService(DocumentoRepository repo, TipoDocumentoRepository tipos,
                            RequerimientoRepository requerimientos, PropuestaRepository propuestas,
                            ObraRepository obras, AlmacenArchivos almacen,
                            HistorialService historial, UsuarioActual actual) {
        this.repo = repo;
        this.tipos = tipos;
        this.requerimientos = requerimientos;
        this.propuestas = propuestas;
        this.obras = obras;
        this.almacen = almacen;
        this.historial = historial;
        this.actual = actual;
    }

    // ---------------------------------------------------------------- tipos documentales (RF-08)

    // Todos los tipos (pantalla de administracion) (RF-08)
    @Transactional(readOnly = true)
    public List<TipoDocumento> todosLosTipos() {
        return tipos.findAllByOrderByNombreAsc();
    }

    // Tipos activos (combo al subir documentos) (RF-08)
    @Transactional(readOnly = true)
    public List<TipoDocumento> tiposActivos() {
        return tipos.findByActivoTrueOrderByNombreAsc();
    }

    // Busca un tipo por id o lanza error si no existe (RF-08)
    @Transactional(readOnly = true)
    public TipoDocumento obtenerTipo(Long id) {
        return tipos.findById(id).orElseThrow(() -> new ReglaNegocioException("El tipo documental no existe."));
    }

    /** Crea o modifica un tipo documental con nombre unico. (RF-08) */
    @Transactional
    public TipoDocumento guardarTipo(TipoDocumento form) {
        boolean nuevo = form.getId() == null;
        String nombre = form.getNombre() == null ? "" : form.getNombre().trim();
        if (nombre.isEmpty()) {
            throw new ReglaNegocioException("Ingrese el nombre del tipo documental.");
        }
        // Nombre repetido sin importar mayusculas
        boolean duplicado = nuevo ? tipos.existsByNombreIgnoreCase(nombre) : tipos.existsByNombreIgnoreCaseAndIdNot(nombre, form.getId());
        if (duplicado) {
            throw new ReglaNegocioException("Ya existe un tipo documental llamado «" + nombre + "».");
        }
        TipoDocumento t = nuevo ? new TipoDocumento() : obtenerTipo(form.getId());
        t.setNombre(nombre);
        t.setObligatorio(form.isObligatorio());        // exigido para enviar propuestas
        t.setConformidad(form.isConformidad());        // acta para cerrar obras
        if (nuevo) {
            t.setActivo(true);
        }
        t = tipos.save(t);
        historial.registrar("TipoDocumento", t.getId(), null, nuevo ? "CREACION" : "MODIFICACION",
                (nuevo ? "Se creó" : "Se modificó") + " el tipo documental " + t.getNombre()
                        + (t.isObligatorio() ? " (obligatorio)" : ""));
        return t;
    }

    // Activa o desactiva un tipo (no se elimina) (RF-08)
    @Transactional
    public void cambiarEstadoTipo(Long id) {
        TipoDocumento t = obtenerTipo(id);
        t.setActivo(!t.isActivo());
        tipos.save(t);
        historial.registrar("TipoDocumento", t.getId(), null, "MODIFICACION",
                "El tipo documental " + t.getNombre() + (t.isActivo() ? " fue activado." : " fue desactivado."));
    }

    // ---------------------------------------------------------------- documentos (RF-07)

    // Todos los documentos (RF-07)
    @Transactional(readOnly = true)
    public List<Documento> todos() {
        return repo.findAllByOrderByFechaSubidaDesc();
    }

    // Documentos de un requerimiento (RF-07)
    @Transactional(readOnly = true)
    public List<Documento> deRequerimiento(Long id) {
        return repo.findByRequerimientoIdOrderByFechaSubidaDesc(id);
    }

    // Documentos de una propuesta (RF-07)
    @Transactional(readOnly = true)
    public List<Documento> dePropuesta(Long id) {
        return repo.findByPropuestaIdOrderByFechaSubidaDesc(id);
    }

    // Documentos de una obra (RF-07)
    @Transactional(readOnly = true)
    public List<Documento> deObra(Long id) {
        return repo.findByObraIdOrderByFechaSubidaDesc(id);
    }

    // Busca un documento por id o lanza error si no existe (RF-07)
    @Transactional(readOnly = true)
    public Documento obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new ReglaNegocioException("El documento no existe."));
    }

    /** Guarda el archivo y registra el documento asociado. (RF-07) */
    @Transactional
    public Documento subir(MultipartFile archivo, Long tipoId, String nombre,
                           Long requerimientoId, Long propuestaId, Long obraId) {
        // --- Validaciones ---
        if (tipoId == null) {
            throw new ReglaNegocioException("Seleccione el tipo de documento.");
        }
        if (requerimientoId == null && propuestaId == null && obraId == null) {    // debe asociarse a algo
            throw new ReglaNegocioException("El documento debe asociarse a un requerimiento, una propuesta o una obra.");
        }
        TipoDocumento tipo = obtenerTipo(tipoId);
        if (!tipo.isActivo()) {                                        // no usar tipos desactivados
            throw new ReglaNegocioException("El tipo documental «" + tipo.getNombre() + "» está desactivado.");
        }
        if (obraId != null) {
            Obra obra = obras.findById(obraId).orElseThrow(() -> new ReglaNegocioException("La obra no existe."));
            if (obra.getEstado() == EstadoObra.CERRADA) {              // obra en solo lectura
                throw new ReglaNegocioException("La obra está cerrada: no se pueden adjuntar documentos.");
            }
        }
        // Valida tipo/tamano y copia el archivo a uploads
        AlmacenArchivos.Guardado g = almacen.guardar(archivo);

        // --- Arma el registro del documento ---
        Documento d = new Documento();
        d.setTipo(tipo);
        d.setNombre(nombre == null || nombre.isBlank() ? g.original : nombre.trim());  // sin nombre = archivo
        d.setArchivoOriginal(g.original);
        d.setArchivoGuardado(g.guardado);
        d.setContentType(g.contentType);
        d.setTamano(g.tamano);
        Long obraHistorial = null;                                     // obra para el historial
        if (requerimientoId != null) {
            d.setRequerimiento(requerimientos.findById(requerimientoId)
                    .orElseThrow(() -> new ReglaNegocioException("El requerimiento no existe.")));
        }
        if (propuestaId != null) {
            d.setPropuesta(propuestas.findById(propuestaId)
                    .orElseThrow(() -> new ReglaNegocioException("La propuesta no existe.")));
        }
        if (obraId != null) {
            d.setObra(obras.findById(obraId).orElseThrow(() -> new ReglaNegocioException("La obra no existe.")));
            obraHistorial = obraId;
        }
        d.setSubidoPor(actual.get());
        d = repo.save(d);
        historial.registrar("Documento", d.getId(), obraHistorial, "CREACION",
                "Se adjuntó el documento «" + d.getNombre() + "» (" + tipo.getNombre() + ") a " + d.getAsociadoA());
        return d;
    }

    /** Los documentos no se eliminan: se anulan con motivo. (RF-07) */
    @Transactional
    public void anular(Long id, String motivo) {
        if (motivo == null || motivo.isBlank()) {                      // motivo obligatorio
            throw new ReglaNegocioException("Indique el motivo de la anulación.");
        }
        Documento d = obtener(id);
        if (d.isAnulado()) {                                           // no se anula dos veces
            throw new ReglaNegocioException("El documento ya está anulado.");
        }
        if (d.getObra() != null && d.getObra().getEstado() == EstadoObra.CERRADA) {
            throw new ReglaNegocioException("La obra está cerrada: sus documentos no se pueden anular.");
        }
        d.setAnulado(true);
        d.setMotivoAnulacion(motivo.trim());
        repo.save(d);
        historial.registrar("Documento", d.getId(), d.getObra() == null ? null : d.getObra().getId(), "ANULACION",
                "Se anuló el documento «" + d.getNombre() + "». Motivo: " + d.getMotivoAnulacion());
    }

    // Archivo fisico del documento (para descargarlo) (RF-07)
    public Resource recurso(Documento d) {
        return almacen.cargar(d.getArchivoGuardado());
    }

    /** RN-08: nombres de los documentos obligatorios que aun no tiene la propuesta. (RF-05, RF-08) */
    @Transactional(readOnly = true)
    public List<String> obligatoriosFaltantes(Long propuestaId) {
        List<String> faltan = new ArrayList<>();
        for (TipoDocumento t : tipos.findByObligatorioTrueAndActivoTrue()) {
            // Falta si no hay un documento vigente de ese tipo en la propuesta
            if (!repo.existsByPropuestaIdAndTipoIdAndAnuladoFalse(propuestaId, t.getId())) {
                faltan.add(t.getNombre());
            }
        }
        return faltan;
    }

    // RF-17: la obra tiene un acta de conformidad vigente
    @Transactional(readOnly = true)
    public boolean tieneConformidad(Long obraId) {
        return repo.existsByObraIdAndTipoConformidadTrueAndAnuladoFalse(obraId);
    }
}
