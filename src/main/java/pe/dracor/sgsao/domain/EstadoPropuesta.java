package pe.dracor.sgsao.domain;

public enum EstadoPropuesta {
    EN_PREPARACION("En preparación"),
    PENDIENTE_RESPUESTA("Pendiente de respuesta"),
    OBSERVADA("Observada"),
    ACEPTADA("Aceptada"),
    RECHAZADA("Rechazada");

    private final String etiqueta;

    EstadoPropuesta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
