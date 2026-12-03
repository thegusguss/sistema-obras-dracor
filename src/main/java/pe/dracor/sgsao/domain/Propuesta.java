package pe.dracor.sgsao.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** RF-05: propuesta o cotizacion enviada al cliente para un requerimiento. */
@Entity                                    // se guarda como tabla en la BD
@Table(name = "propuestas")                // nombre de la tabla
public class Propuesta {

    @Id                                                    // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // autoincremental
    private Long id;

    // Requerimiento al que responde (obligatorio)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "requerimiento_id")
    private Requerimiento requerimiento;

    @Column(nullable = false, precision = 14, scale = 2)  // hasta 12 enteros y 2 decimales
    private BigDecimal monto;                  // monto cotizado (BigDecimal evita redondeos)

    private LocalDate fechaEnvio;              // cuando se envio al cliente

    @Enumerated(EnumType.STRING)               // se guarda el nombre del enum
    @Column(nullable = false, length = 30)
    private EstadoPropuesta estado = EstadoPropuesta.EN_PREPARACION;   // estado inicial

    @Column(length = 1000)
    private String detalle;                    // alcance o descripcion de la propuesta

    // Usuario que la registro
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "registrado_por_id")
    private Usuario registradoPor;

    private LocalDateTime fechaRegistro = LocalDateTime.now();    // cuando se registro

    // Constructor vacio requerido por JPA
    public Propuesta() {
    }

    // ----- Getters y setters (los usan JPA, los formularios y las vistas) -----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Requerimiento getRequerimiento() {
        return requerimiento;
    }

    public void setRequerimiento(Requerimiento requerimiento) {
        this.requerimiento = requerimiento;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public LocalDate getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(LocalDate fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public EstadoPropuesta getEstado() {
        return estado;
    }

    public void setEstado(EstadoPropuesta estado) {
        this.estado = estado;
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


    public String getCodigo() {
        return String.format("PRO-%04d", id == null ? 0 : id);
    }
}
