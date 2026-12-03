package pe.dracor.sgsao.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** RF-01 y RF-02: usuario que ingresa al sistema, con uno o varios perfiles. */
@Entity                                    // se guarda como tabla en la BD
@Table(name = "usuarios")                  // nombre de la tabla
public class Usuario {

    @Id                                                    // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // autoincremental
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombres;

    @Column(nullable = false, length = 80)
    private String apellidos;

    @Column(length = 8)
    private String dni;                        // DNI de 8 digitos (opcional)

    @Column(nullable = false, unique = true, length = 40)
    private String username;                   // nombre de ingreso, unico

    @Column(nullable = false, length = 100)
    private String password;                   // clave cifrada con BCrypt

    private boolean activo = true;             // desactivado = no puede ingresar

    // Perfiles del usuario: se guardan en la tabla aparte usuario_roles
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_roles", joinColumns = @JoinColumn(name = "usuario_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "rol", length = 30)
    private Set<Rol> roles = new HashSet<>();

    private int intentosFallidos;              // contador de logins fallidos (RNF-05)

    private LocalDateTime bloqueadoHasta;      // fin del bloqueo temporal

    private LocalDateTime fechaCreacion = LocalDateTime.now();    // alta del usuario

    // Constructor vacio requerido por JPA
    public Usuario() {
    }

    // ----- Getters y setters (los usan JPA, los formularios y las vistas) -----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Set<Rol> getRoles() {
        return roles;
    }

    public void setRoles(Set<Rol> roles) {
        this.roles = roles;
    }

    public int getIntentosFallidos() {
        return intentosFallidos;
    }

    public void setIntentosFallidos(int intentosFallidos) {
        this.intentosFallidos = intentosFallidos;
    }

    public LocalDateTime getBloqueadoHasta() {
        return bloqueadoHasta;
    }

    public void setBloqueadoHasta(LocalDateTime bloqueadoHasta) {
        this.bloqueadoHasta = bloqueadoHasta;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }


    // Nombre completo para mostrar en pantalla
    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    // Indica si el usuario tiene un perfil (se usa para permisos en servicios y vistas)
    public boolean tieneRol(Rol rol) {
        return roles != null && roles.contains(rol);
    }

    // Perfiles separados por coma, p. ej. "Administrador, Supervisor"
    public String getRolesTexto() {
        StringBuilder sb = new StringBuilder();        // arma el texto
        for (Rol r : roles) {
            if (sb.length() > 0) {
                sb.append(", ");                    // separador entre perfiles
            }
            sb.append(r.getEtiqueta());
        }
        return sb.toString();
    }
}
