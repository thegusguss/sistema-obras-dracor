package pe.dracor.sgsao.domain;

/** Estados de una propuesta o cotizacion (RF-05, RF-06). */
public enum EstadoPropuesta {
    EN_PREPARACION("En preparación"),              // se esta elaborando
    PENDIENTE_RESPUESTA("Pendiente de respuesta"), // enviada al cliente
    OBSERVADA("Observada"),                        // el cliente hizo observaciones
    ACEPTADA("Aceptada"),                          // aprobada: puede generar una obra
    RECHAZADA("Rechazada");                        // el cliente no la acepto

    // Texto legible que se muestra en pantalla
    private final String etiqueta;

    // Constructor del enum: asocia cada valor con su etiqueta
    EstadoPropuesta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    // Devuelve la etiqueta para las vistas y reportes
    public String getEtiqueta() {
        return etiqueta;
    }
}
