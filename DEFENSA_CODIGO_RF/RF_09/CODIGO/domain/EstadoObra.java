package pe.dracor.sgsao.domain;

/** Ciclo de vida de una obra o servicio (RF-09, RF-17). */
public enum EstadoObra {
    PLANIFICADA("Planificada"),        // creada, aun sin avances
    EN_EJECUCION("En ejecución"),      // ya tiene avances registrados
    PARALIZADA("Paralizada"),          // detenida temporalmente
    FINALIZADA("Finalizada"),          // trabajos al 100 %, falta el cierre
    CERRADA("Cerrada");                // cierre formal: queda en solo lectura

    // Texto legible que se muestra en pantalla
    private final String etiqueta;

    // Constructor del enum: asocia cada valor con su etiqueta
    EstadoObra(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    // Devuelve la etiqueta para las vistas y reportes
    public String getEtiqueta() {
        return etiqueta;
    }
}
