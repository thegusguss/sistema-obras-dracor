package pe.dracor.sgsao.domain;

/** Clasificacion de los clientes (RF-03). */
public enum TipoCliente {
    ENTIDAD_PUBLICA("Entidad pública"),    // municipalidad, gobierno regional, etc.
    CLIENTE_PRIVADO("Cliente privado");    // empresa o persona particular

    // Texto legible que se muestra en pantalla
    private final String etiqueta;

    // Constructor del enum: asocia cada valor con su etiqueta
    TipoCliente(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    // Devuelve la etiqueta para las vistas y reportes
    public String getEtiqueta() {
        return etiqueta;
    }
}
