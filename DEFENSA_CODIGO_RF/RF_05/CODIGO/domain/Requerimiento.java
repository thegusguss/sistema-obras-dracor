package pe.dracor.sgsao.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** RF-04: necesidad que un cliente comunica a DRACOR (origen de una propuesta). */
@Entity                                    // se guarda como tabla en la BD
@Table(name = "requerimientos")            // nombre de la tabla
public class Requerimiento {

    @Id                                                    // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // autoincremental
    private Long id;

    // Cliente que hace el requerimiento (obligatorio)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Column(nullable = false, length = 2000)
    private String descripcion;                // que necesita el cliente

    @Enumerated(EnumType.STRING)               // se guarda el nombre del enum
    @Column(nullable = false, length = 30)
    private OrigenRequerimiento origen;        // medio por el que llego

    @Column(nullable = false)
    private LocalDate fechaRecepcion;          // cuando se recibio

    private LocalDate fechaLimite;             // plazo para responder (opcional)

    // Usuario que lo registro
    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "registrado_por_id")
    private Usuario registradoPor;

    private LocalDateTime fechaRegistro = LocalDateTime.now();    // cuando se registro

    // Constructor vacio requerido por JPA
    public Requerimiento() {
    }

    // ----- Getters y setters (los usan JPA, los formularios y las vistas) -----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public OrigenRequerimiento getOrigen() {
        return origen;
    }

    public void setOrigen(OrigenRequerimiento origen) {
        this.origen = origen;
    }

    public LocalDate getFechaRecepcion() {
        return fechaRecepcion;
    }

    public void setFechaRecepcion(LocalDate fechaRecepcion) {
        this.fechaRecepcion = fechaRecepcion;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public void setFechaLimite(LocalDate fechaLimite) {
        this.fechaLimite = fechaLimite;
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
