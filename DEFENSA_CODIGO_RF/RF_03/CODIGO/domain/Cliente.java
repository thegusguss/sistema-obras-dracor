package pe.dracor.sgsao.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** RF-03: cliente o entidad que contrata obras o servicios a DRACOR. */
@Entity                                    // se guarda como tabla en la BD
@Table(name = "clientes")                  // nombre de la tabla
public class Cliente {

    @Id                                                    // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // autoincremental
    private Long id;

    @Enumerated(EnumType.STRING)               // se guarda el nombre del enum
    @Column(nullable = false, length = 30)
    private TipoCliente tipo;                  // entidad publica o cliente privado

    @Column(nullable = false, length = 200)
    private String razonSocial;                // nombre o razon social

    @Column(nullable = false, unique = true, length = 11)
    private String ruc;                        // RUC de 11 digitos, unico (RN-01)

    @Column(length = 200)
    private String direccion;                  // datos de contacto opcionales

    @Column(length = 120)
    private String personaContacto;

    @Column(length = 30)
    private String telefono;

    @Column(length = 120)
    private String correo;

    private boolean activo = true;             // no se borra, se desactiva (RN-03)

    // Constructor vacio requerido por JPA
    public Cliente() {
    }

    // ----- Getters y setters (los usan JPA, los formularios y las vistas) -----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TipoCliente getTipo() {
        return tipo;
    }

    public void setTipo(TipoCliente tipo) {
        this.tipo = tipo;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getPersonaContacto() {
        return personaContacto;
    }

    public void setPersonaContacto(String personaContacto) {
        this.personaContacto = personaContacto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

}
