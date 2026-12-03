package pe.dracor.sgsao.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** RF-14: foto o archivo que respalda el avance o una incidencia de la obra. */
@Entity                                    // se guarda como tabla en la BD
@Table(name = "evidencias")                // nombre de la tabla
public class Evidencia {

    @Id                                                    // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // autoincremental
    private Long id;

    // Obra a la que pertenece (obligatoria)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "obra_id")
    private Obra obra;

    // Actividad relacionada (opcional)
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "actividad_id")
    private Actividad actividad;

    // Incidencia relacionada (opcional)
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "incidencia_id")
    private Incidencia incidencia;

    @Column(length = 300)
    private String descripcion;                // que muestra la evidencia

    @Column(nullable = false, length = 200)
    private String archivoOriginal;            // nombre con el que se subio

    @Column(nullable = false, length = 100)
    private String archivoGuardado;            // nombre unico en la carpeta uploads

    @Column(length = 120)
    private String contentType;                // tipo MIME (image/jpeg, etc.)

    private long tamano;                       // tamano en bytes

    // Usuario que la subio
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "subida_por_id")
    private Usuario subidaPor;

    private LocalDateTime fechaSubida = LocalDateTime.now();    // cuando se subio

    private boolean anulada;                   // no se borra, se anula

    @Column(length = 400)
    private String motivoAnulacion;            // por que se anulo

    // Constructor vacio requerido por JPA
    public Evidencia() {
    }

    // ----- Getters y setters (los usan JPA, los formularios y las vistas) -----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Obra getObra() {
        return obra;
    }

    public void setObra(Obra obra) {
        this.obra = obra;
    }

    public Actividad getActividad() {
        return actividad;
    }

    public void setActividad(Actividad actividad) {
        this.actividad = actividad;
    }

    public Incidencia getIncidencia() {
        return incidencia;
    }

    public void setIncidencia(Incidencia incidencia) {
        this.incidencia = incidencia;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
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

    public Usuario getSubidaPor() {
        return subidaPor;
    }

    public void setSubidaPor(Usuario subidaPor) {
        this.subidaPor = subidaPor;
    }

    public LocalDateTime getFechaSubida() {
        return fechaSubida;
    }

    public void setFechaSubida(LocalDateTime fechaSubida) {
        this.fechaSubida = fechaSubida;
    }

    public boolean isAnulada() {
        return anulada;
    }

    public void setAnulada(boolean anulada) {
        this.anulada = anulada;
    }

    public String getMotivoAnulacion() {
        return motivoAnulacion;
    }

    public void setMotivoAnulacion(String motivoAnulacion) {
        this.motivoAnulacion = motivoAnulacion;
    }


    public boolean isImagen() {
        return contentType != null && contentType.startsWith("image/");
    }
}
