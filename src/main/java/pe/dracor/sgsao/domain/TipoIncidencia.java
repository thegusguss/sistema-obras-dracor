package pe.dracor.sgsao.domain;

/** Categorias de incidencias que pueden ocurrir en obra (RF-13). */
public enum TipoIncidencia {
    CLIMATICA("Climática"),                // lluvia, viento, etc.
    MATERIALES("Materiales"),              // falta o demora de materiales
    PERSONAL("Personal"),                  // ausencias o falta de personal
    EQUIPOS("Equipos y maquinaria"),       // fallas de equipos
    SEGURIDAD("Seguridad"),                // accidentes o riesgos
    TECNICA("Técnica"),                    // problemas de diseño o ejecucion
    ADMINISTRATIVA("Administrativa"),      // permisos, tramites, pagos
    OTRA("Otra");                          // cualquier otro caso

    // Texto legible que se muestra en pantalla
    private final String etiqueta;

    // Constructor del enum: asocia cada valor con su etiqueta
    TipoIncidencia(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    // Devuelve la etiqueta para las vistas y reportes
    public String getEtiqueta() {
        return etiqueta;
    }
}
