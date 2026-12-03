package pe.dracor.sgsao.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** RF-15 y RN-19: registro de auditoria (que cambio, quien y cuando). */
@Entity                                        // se guarda como tabla en la BD
@Table(name = "historial_actualizaciones")     // nombre de la tabla
public class HistorialActualizacion {

    @Id                                                    // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // autoincremental
    private Long id;

    @Column(nullable = false, length = 40)
    private String entidad;                    // tipo de registro: Obra, Cliente, etc.

    private Long entidadId;                    // id del registro afectado

    private Long obraId;                       // obra relacionada (para filtrar por obra)

    @Column(nullable = false, length = 30)
    private String accion;                     // CREACION, MODIFICACION, AVANCE...

    @Column(length = 800)
    private String detalle;                    // descripcion legible del cambio

    @Column(length = 120)
    private String usuario;                    // nombre de usuario que hizo el cambio

    @Column(nullable = false)
    private LocalDateTime fechaHora = LocalDateTime.now();    // momento del cambio

    // Constructor vacio requerido por JPA
    public HistorialActualizacion() {
    }

    // ----- Getters y setters (los usan JPA, los formularios y las vistas) -----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEntidad() {
        return entidad;
    }

    public void setEntidad(String entidad) {
        this.entidad = entidad;
    }

    public Long getEntidadId() {
        return entidadId;
    }

    public void setEntidadId(Long entidadId) {
        this.entidadId = entidadId;
    }

    public Long getObraId() {
        return obraId;
    }

    public void setObraId(Long obraId) {
        this.obraId = obraId;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

}
