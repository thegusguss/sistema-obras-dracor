package pe.dracor.sgsao.domain;

/** Estados posibles de una incidencia de obra (RF-13). */
public enum EstadoIncidencia {
    ABIERTA("Abierta"),            // registrada y aun sin solucion
    RESUELTA("Resuelta");          // se registro su solucion

    // Texto legible que se muestra en pantalla
    private final String etiqueta;

    // Constructor del enum: asocia cada valor con su etiqueta
    EstadoIncidencia(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    // Devuelve la etiqueta para las vistas y reportes
    public String getEtiqueta() {
        return etiqueta;
    }
}
