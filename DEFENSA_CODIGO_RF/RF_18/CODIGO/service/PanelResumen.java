package pe.dracor.sgsao.service;

import java.util.List;
import java.util.Map;

/** Datos del panel de obras (RF-18). Objeto inmutable que lee la vista. */
public class PanelResumen {

    private final Map<String, Long> obrasPorEstado;        // estado -> cantidad de obras
    private final Map<String, Long> propuestasPorEstado;   // estado -> cantidad de propuestas
    private final int totalObras;                          // total de obras registradas
    private final long retrasadas;                         // obras con atraso
    private final int vencidas;                            // actividades vencidas
    private final int porVencer;                           // actividades por vencer
    private final long incidenciasAbiertas;                // incidencias sin resolver
    private final double avancePromedio;                   // avance medio de obras activas
    private final List<ObraResumen> obrasActivas;          // primeras obras activas

    // Recibe todos los valores ya calculados por DashboardService
    public PanelResumen(Map<String, Long> obrasPorEstado, Map<String, Long> propuestasPorEstado, int totalObras,
                        long retrasadas, int vencidas, int porVencer, long incidenciasAbiertas,
                        double avancePromedio, List<ObraResumen> obrasActivas) {
        this.obrasPorEstado = obrasPorEstado;
        this.propuestasPorEstado = propuestasPorEstado;
        this.totalObras = totalObras;
        this.retrasadas = retrasadas;
        this.vencidas = vencidas;
        this.porVencer = porVencer;
        this.incidenciasAbiertas = incidenciasAbiertas;
        this.avancePromedio = avancePromedio;
        this.obrasActivas = obrasActivas;
    }

    // ----- Getters que usa la plantilla panel.html -----

    public Map<String, Long> getObrasPorEstado() {
        return obrasPorEstado;
    }

    public Map<String, Long> getPropuestasPorEstado() {
        return propuestasPorEstado;
    }

    public int getTotalObras() {
        return totalObras;
    }

    public long getRetrasadas() {
        return retrasadas;
    }

    public int getVencidas() {
        return vencidas;
    }

    public int getPorVencer() {
        return porVencer;
    }

    public long getIncidenciasAbiertas() {
        return incidenciasAbiertas;
    }

    public double getAvancePromedio() {
        return avancePromedio;
    }

    public List<ObraResumen> getObrasActivas() {
        return obrasActivas;
    }
}
