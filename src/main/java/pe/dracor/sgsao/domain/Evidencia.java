package pe.dracor.sgsao.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "evidencias")
public class Evidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "obra_id")
    private Obra obra;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "actividad_id")
    private Actividad actividad;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "incidencia_id")
    private Incidencia incidencia;

    @Column(length = 300)
    private String descripcion;

    @Column(nullable = false, length = 200)
    private String archivoOriginal;

    @Column(nullable = false, length = 100)
    private String archivoGuardado;

    @Column(length = 120)
    private String contentType;

    private long tamano;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "subida_por_id")
    private Usuario subidaPor;

    private LocalDateTime fechaSubida = LocalDateTime.now();

    private boolean anulada;

    @Column(length = 400)
    private String motivoAnulacion;

    public Evidencia() {
    }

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
