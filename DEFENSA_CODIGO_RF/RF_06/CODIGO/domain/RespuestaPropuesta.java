package pe.dracor.sgsao.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** RF-06: respuesta u observacion del cliente sobre una propuesta. */
@Entity                                    // se guarda como tabla en la BD
@Table(name = "respuestas_propuesta")      // nombre de la tabla
public class RespuestaPropuesta {

    @Id                                                    // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // autoincremental
    private Long id;

    // Propuesta a la que responde (obligatoria)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "propuesta_id")
    private Propuesta propuesta;

    @Enumerated(EnumType.STRING)               // se guarda el nombre del enum
    @Column(nullable = false, length = 20)
    private TipoRespuesta tipo;                // RESPUESTA u OBSERVACION

    @Column(nullable = false)
    private LocalDate fecha;                   // fecha en que respondio el cliente

    @Column(nullable = false, length = 1500)
    private String detalle;                    // texto de la respuesta

    // Usuario que la registro en el sistema
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "registrado_por_id")
    private Usuario registradoPor;

    private LocalDateTime fechaRegistro = LocalDateTime.now();    // cuando se registro

    // Constructor vacio requerido por JPA
    public RespuestaPropuesta() {
    }

    // ----- Getters y setters (los usan JPA, los formularios y las vistas) -----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Propuesta getPropuesta() {
        return propuesta;
    }

    public void setPropuesta(Propuesta propuesta) {
        this.propuesta = propuesta;
    }

    public TipoRespuesta getTipo() {
        return tipo;
    }

    public void setTipo(TipoRespuesta tipo) {
        this.tipo = tipo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public Usuario getRegistradoPor() {
        return registradoPor;
    }

    public void setRegistradoPor(Usuario registradoPor) {
        this.registradoPor = registradoPor;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

}
