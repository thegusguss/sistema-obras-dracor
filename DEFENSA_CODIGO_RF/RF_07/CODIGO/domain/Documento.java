package pe.dracor.sgsao.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** RF-07: documento cargado (contrato, plano, acta...) ligado a requerimiento, propuesta u obra. */
@Entity                                    // se guarda como tabla en la BD
@Table(name = "documentos")                // nombre de la tabla
public class Documento {

    @Id                                                    // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // autoincremental
    private Long id;

    // Tipo documental (obligatorio)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "tipo_documento_id")
    private TipoDocumento tipo;

    @Column(nullable = false, length = 150)
    private String nombre;                     // nombre descriptivo del documento

    @Column(nullable = false, length = 200)
    private String archivoOriginal;            // nombre con el que se subio

    @Column(nullable = false, length = 100)
    private String archivoGuardado;            // nombre unico en la carpeta uploads

    @Column(length = 120)
    private String contentType;                // tipo MIME (application/pdf, etc.)

    private long tamano;                       // tamano en bytes

    // Puede asociarse a un requerimiento, una propuesta o una obra
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "requerimiento_id")
    private Requerimiento requerimiento;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "propuesta_id")
    private Propuesta propuesta;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "obra_id")
    private Obra obra;

    // Usuario que lo subio
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "subido_por_id")
    private Usuario subidoPor;

    private LocalDateTime fechaSubida = LocalDateTime.now();    // cuando se subio

    private boolean anulado;                   // no se borra, se anula

    @Column(length = 400)
    private String motivoAnulacion;            // por que se anulo

    // Constructor vacio requerido por JPA
    public Documento() {
    }

    // ----- Getters y setters (los usan JPA, los formularios y las vistas) -----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TipoDocumento getTipo() {
        return tipo;
    }

    public void setTipo(TipoDocumento tipo) {
        this.tipo = tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getArchivoOriginal() {
        return archivoOriginal;
    }

    public void setArchivoOriginal(String archivoOriginal) {
        this.archivoOriginal = archivoOriginal;
    }

    public String getArchivoGuardado() {
        return archivoGuardado;
    }

    public void setArchivoGuardado(String archivoGuardado) {
        this.archivoGuardado = archivoGuardado;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public long getTamano() {
        return tamano;
    }

    public void setTamano(long tamano) {
        this.tamano = tamano;
    }

    public Requerimiento getRequerimiento() {
        return requerimiento;
    }

    public void setRequerimiento(Requerimiento requerimiento) {
        this.requerimiento = requerimiento;
    }

    public Propuesta getPropuesta() {
        return propuesta;
    }

    public void setPropuesta(Propuesta propuesta) {
        this.propuesta = propuesta;
    }

    public Obra getObra() {
        return obra;
    }

    public void setObra(Obra obra) {
        this.obra = obra;
    }

    public Usuario getSubidoPor() {
        return subidoPor;
    }

    public void setSubidoPor(Usuario subidoPor) {
        this.subidoPor = subidoPor;
    }

    public LocalDateTime getFechaSubida() {
        return fechaSubida;
    }

    public void setFechaSubida(LocalDateTime fechaSubida) {
        this.fechaSubida = fechaSubida;
    }

    public boolean isAnulado() {
        return anulado;
    }

    public void setAnulado(boolean anulado) {
        this.anulado = anulado;
    }

    public String getMotivoAnulacion() {
        return motivoAnulacion;
    }

    public void setMotivoAnulacion(String motivoAnulacion) {
        this.motivoAnulacion = motivoAnulacion;
    }


    public String getTamanoTexto() {
        if (tamano < 1024) {
            return tamano + " B";
        }
        if (tamano < 1024 * 1024) {
            return (tamano / 1024) + " KB";
        }
        return String.format("%.1f MB", tamano / (1024.0 * 1024.0));
    }

    public String getAsociadoA() {
        if (obra != null) {
            return "Obra " + obra.getCodigo();
        }
        if (propuesta != null) {
            return "Propuesta " + propuesta.getCodigo();
        }
        if (requerimiento != null) {
            return "Requerimiento REQ-" + String.format("%04d", requerimiento.getId());
        }
        return "-";
    }
}
