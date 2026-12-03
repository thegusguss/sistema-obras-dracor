package pe.dracor.sgsao.domain;

/** Documento que da origen a una obra (RF-09). */
public enum OrigenObra {
    PROPUESTA_ACEPTADA("Propuesta aceptada"),  // nace de una propuesta aprobada
    ORDEN_SERVICIO("Orden de servicio"),       // nace de una orden del cliente
    CONTRATO("Contrato");                      // nace de un contrato firmado

    // Texto legible que se muestra en pantalla
    private final String etiqueta;

    // Constructor del enum: asocia cada valor con su etiqueta
    OrigenObra(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    // Devuelve la etiqueta para las vistas y reportes
    public String getEtiqueta() {
        return etiqueta;
    }
}
