package pe.dracor.sgsao.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** RF-09: obra o servicio que DRACOR ejecuta para un cliente. */
@Entity                                    // se guarda como tabla en la BD
@Table(name = "obras")                     // nombre de la tabla
public class Obra {

    @Id                                                    // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // autoincremental
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;                     // codigo interno unico (ej. OB-2026-001)

    @Column(nullable = false, length = 200)
    private String nombre;                     // nombre de la obra

    // Cliente para quien se ejecuta (obligatorio)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    // Propuesta aceptada de la que nace (solo si el origen es propuesta)
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "propuesta_id")
    private Propuesta propuesta;

    @Enumerated(EnumType.STRING)               // se guarda el nombre del enum
    @Column(nullable = false, length = 30)
    private OrigenObra origen;                 // propuesta, orden de servicio o contrato

    @Column(length = 60)
    private String nroOrdenContrato;           // numero de orden o contrato

    @Column(length = 200)
    private String ubicacion;                  // lugar de la obra

    @Column(nullable = false)
    private LocalDate fechaInicio;             // inicio planificado

    @Column(nullable = false)
    private LocalDate fechaFin;                // fin planificado

    private LocalDate fechaTermino;            // fin real (al cerrar)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoObra estado = EstadoObra.PLANIFICADA;    // estado inicial

    // Jefe de proyecto a cargo
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "jefe_id")
    private Usuario jefe;

    private boolean requiereConformidad = true; // exige acta de conformidad para cerrar

    @Column(length = 1000)
    private String observacionCierre;          // comentario del cierre formal

    private LocalDateTime fechaRegistro = LocalDateTime.now();    // cuando se registro

    // Constructor vacio requerido por JPA
    public Obra() {
    }

    // ----- Getters y setters (los usan JPA, los formularios y las vistas) -----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Propuesta getPropuesta() {
        return propuesta;
    }

    public void setPropuesta(Propuesta propuesta) {
        this.propuesta = propuesta;
    }

    public OrigenObra getOrigen() {
        return origen;
    }

    public void setOrigen(OrigenObra origen) {
        this.origen = origen;
    }

    public String getNroOrdenContrato() {
        return nroOrdenContrato;
    }

    public void setNroOrdenContrato(String nroOrdenContrato) {
        this.nroOrdenContrato = nroOrdenContrato;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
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

    public LocalDate getFechaTermino() {
        return fechaTermino;
    }

    public void setFechaTermino(LocalDate fechaTermino) {
        this.fechaTermino = fechaTermino;
    }

    public EstadoObra getEstado() {
        return estado;
    }

    public void setEstado(EstadoObra estado) {
        this.estado = estado;
    }

    public Usuario getJefe() {
        return jefe;
    }

    public void setJefe(Usuario jefe) {
        this.jefe = jefe;
    }

    public boolean isRequiereConformidad() {
        return requiereConformidad;
    }

    public void setRequiereConformidad(boolean requiereConformidad) {
        this.requiereConformidad = requiereConformidad;
    }

    public String getObservacionCierre() {
        return observacionCierre;
    }

    public void setObservacionCierre(String observacionCierre) {
        this.observacionCierre = observacionCierre;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

}
