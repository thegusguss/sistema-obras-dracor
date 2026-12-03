package pe.dracor.sgsao.domain;

/** Tipo de comunicacion del cliente sobre una propuesta (RF-06). */
public enum TipoRespuesta {
    RESPUESTA("Respuesta"),        // el cliente acepta o rechaza
    OBSERVACION("Observación");    // el cliente pide cambios

    // Texto legible que se muestra en pantalla
    private final String etiqueta;

    // Constructor del enum: asocia cada valor con su etiqueta
    TipoRespuesta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    // Devuelve la etiqueta para las vistas y reportes
    public String getEtiqueta() {
        return etiqueta;
    }
}
