package pe.dracor.sgsao.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** RF-11: cada registro de avance de una actividad (queda como historial). */
@Entity                                    // se guarda como tabla en la BD
@Table(name = "avances_actividad")         // nombre de la tabla
public class AvanceActividad {

    @Id                                                    // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // autoincremental
    private Long id;

    // Actividad que avanzo (obligatoria)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "actividad_id")
    private Actividad actividad;

    private int porcentaje;                    // avance alcanzado (0 a 100)

    @Column(nullable = false)
    private LocalDate fecha;                   // fecha real del avance

    @Column(length = 800)
    private String observacion;                // comentario opcional

    @Column(length = 500)
    private String motivoRetroceso;            // obligatorio si el avance bajo (RN-10)

    // Usuario que registro el avance
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private LocalDateTime fechaRegistro = LocalDateTime.now();    // cuando se registro

    // Constructor vacio requerido por JPA
    public AvanceActividad() {
    }

    // ----- Getters y setters (los usan JPA, los formularios y las vistas) -----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Actividad getActividad() {
        return actividad;
    }

    public void setActividad(Actividad actividad) {
        this.actividad = actividad;
    }

    public int getPorcentaje() {
        return porcentaje;
    }

    public void setPorcentaje(int porcentaje) {
        this.porcentaje = porcentaje;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public String getMotivoRetroceso() {
        return motivoRetroceso;
    }

    public void setMotivoRetroceso(String motivoRetroceso) {
        this.motivoRetroceso = motivoRetroceso;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

}
