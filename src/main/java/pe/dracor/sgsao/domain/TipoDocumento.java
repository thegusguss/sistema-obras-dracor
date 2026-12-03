package pe.dracor.sgsao.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** RF-08: tipo documental (contrato, plano, acta de conformidad, etc.). */
@Entity                                    // se guarda como tabla en la BD
@Table(name = "tipos_documento")           // nombre de la tabla
public class TipoDocumento {

    @Id                                                    // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // autoincremental en MySQL
    private Long id;

    @Column(nullable = false, unique = true, length = 80)  // obligatorio y sin repetir
    private String nombre;

    private boolean obligatorio;       // debe existir antes de ciertas acciones

    private boolean conformidad;       // es el acta de conformidad (cierre de obra)

    private boolean activo = true;     // desactivado = no se usa en nuevos documentos

    // Constructor vacio requerido por JPA
    public TipoDocumento() {
    }

    // ----- Getters y setters (los usan JPA y los formularios) -----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public boolean isObligatorio() {
        return obligatorio;
    }

    public void setObligatorio(boolean obligatorio) {
        this.obligatorio = obligatorio;
    }

    public boolean isConformidad() {
        return conformidad;
    }

    public void setConformidad(boolean conformidad) {
        this.conformidad = conformidad;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

}
