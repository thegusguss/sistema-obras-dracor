package pe.dracor.sgsao.domain;

/** Medio por el que llego un requerimiento del cliente (RF-04). */
public enum OrigenRequerimiento {
    CONTACTO_DIRECTO("Contacto directo"),      // visita o llamada
    CONVOCATORIA("Convocatoria"),              // proceso de seleccion publico
    CORREO("Correo electrónico"),
    WHATSAPP("WhatsApp"),
    DOCUMENTO_FISICO("Documento físico"),      // carta u oficio impreso
    OTRO("Otro");

    // Texto legible que se muestra en pantalla
    private final String etiqueta;

    // Constructor del enum: asocia cada valor con su etiqueta
    OrigenRequerimiento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    // Devuelve la etiqueta para las vistas y reportes
    public String getEtiqueta() {
        return etiqueta;
    }
}
