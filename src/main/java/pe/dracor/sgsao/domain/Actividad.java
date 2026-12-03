package pe.dracor.sgsao.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** RF-10: tarea planificada dentro de una obra, con responsable, plazo y peso. */
@Entity                                    // se guarda como tabla en la BD
@Table(name = "actividades")               // nombre de la tabla
public class Actividad {

    @Id                                                    // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // autoincremental
    private Long id;

    // Obra a la que pertenece (obligatoria)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "obra_id")
    private Obra obra;

    @Column(nullable = false, length = 150)
    private String nombre;                     // nombre de la actividad

    @Column(length = 600)
    private String descripcion;                // detalle opcional

    // Usuario responsable de ejecutarla
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "responsable_id")
    private Usuario responsable;

    @Column(nullable = false)
    private LocalDate fechaInicio;             // inicio planificado

    @Column(nullable = false)
    private LocalDate fechaFin;                // fin planificado (para alertas)

    private int peso = 1;                      // importancia en el avance ponderado (RF-12)

    private int avance;                        // avance actual (0 a 100)

    private boolean justificada;               // atraso justificado: no cuenta como vencida

    @Column(length = 500)
    private String justificacion;              // motivo del atraso

    private LocalDateTime ultimaActualizacion; // ultimo avance registrado

    // Constructor vacio requerido por JPA
    public Actividad() {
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

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Usuario getResponsable() {
        return responsable;
    }

    public void setResponsable(Usuario responsable) {
        this.responsable = responsable;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public int getPeso() {
        return peso;
    }

    public void setPeso(int peso) {
        this.peso = peso;
    }

    public int getAvance() {
        return avance;
    }

    public void setAvance(int avance) {
        this.avance = avance;
    }

    public boolean isJustificada() {
        return justificada;
    }

    public void setJustificada(boolean justificada) {
        this.justificada = justificada;
    }

    public String getJustificacion() {
        return justificacion;
    }

    public void setJustificacion(String justificacion) {
        this.justificacion = justificacion;
    }

    public LocalDateTime getUltimaActualizacion() {
        return ultimaActualizacion;
    }

    public void setUltimaActualizacion(LocalDateTime ultimaActualizacion) {
        this.ultimaActualizacion = ultimaActualizacion;
    }


    public String getEstadoTexto() {
        if (avance >= 100) {
            return "Terminada";
        }
        return avance <= 0 ? "Pendiente" : "En proceso";
    }

    public boolean isTerminada() {
        return avance >= 100;
    }
}
