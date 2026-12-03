package pe.dracor.sgsao.domain;

/**
 * Perfiles de usuario (RF-02). Un usuario puede tener varios.
 * Spring Security los usa como "ROLE_" + nombre para dar permisos.
 */
public enum Rol {
    ADMINISTRADOR("Administrador"),        // acceso total
    JEFE_PROYECTO("Jefe de proyecto"),     // comercial, obras, cierre y reportes
    SUPERVISOR("Supervisor"),              // avances, incidencias y evidencias
    ADMINISTRATIVO("Administrativo");      // clientes, propuestas y documentos

    // Texto legible que se muestra en pantalla
    private final String etiqueta;

    // Constructor del enum: asocia cada valor con su etiqueta
    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    // Devuelve la etiqueta para las vistas y reportes
    public String getEtiqueta() {
        return etiqueta;
    }
}
