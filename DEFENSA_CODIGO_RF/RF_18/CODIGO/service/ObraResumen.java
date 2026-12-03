package pe.dracor.sgsao.service;

import pe.dracor.sgsao.domain.Obra;

/** Obra con sus indicadores calculados (avance, actividades vencidas e incidencias abiertas). */
public class ObraResumen {

    private final Obra obra;                   // obra resumida
    private final double avance;               // avance ponderado (0 a 100)
    private final int totalActividades;        // actividades planificadas
    private final int terminadas;              // actividades al 100 %
    private final int vencidas;                // actividades vencidas
    private final long incidenciasAbiertas;    // incidencias sin resolver
    private final boolean retrasada;           // tiene actividades vencidas

    // Recibe los valores ya calculados por ObraService
    public ObraResumen(Obra obra, double avance, int totalActividades, int terminadas, int vencidas,
                       long incidenciasAbiertas, boolean retrasada) {
        this.obra = obra;
        this.avance = avance;
        this.totalActividades = totalActividades;
        this.terminadas = terminadas;
        this.vencidas = vencidas;
        this.incidenciasAbiertas = incidenciasAbiertas;
        this.retrasada = retrasada;
    }

    // ----- Getters que usan las vistas -----

    public Obra getObra() {
        return obra;
    }

    public double getAvance() {
        return avance;
    }

    // Avance redondeado para la barra de progreso
    public int getAvanceEntero() {
        return (int) Math.round(avance);
    }

    public int getTotalActividades() {
        return totalActividades;
    }

    public int getTerminadas() {
        return terminadas;
    }

    public int getVencidas() {
        return vencidas;
    }

    public long getIncidenciasAbiertas() {
        return incidenciasAbiertas;
    }

    public boolean isRetrasada() {
        return retrasada;
    }

    /** RN-15: una obra con actividades vencidas se muestra como retrasada. */
    public String getEstadoTexto() {
        return retrasada ? "Retrasada" : obra.getEstado().getEtiqueta();
    }

    // Color de la etiqueta (clase de Bootstrap) segun el estado
    public String getBadge() {
        if (retrasada) {
            return "danger";                       // rojo
        }
        switch (obra.getEstado()) {
            case EN_EJECUCION:
                return "primary";                  // azul
            case PARALIZADA:
                return "warning";                  // amarillo
            case FINALIZADA:
                return "success";                  // verde
            case CERRADA:
                return "dark";                     // negro
            default:
                return "secondary";                // gris (planificada)
        }
    }
}
