package pe.dracor.sgsao.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.dracor.sgsao.domain.EstadoIncidencia;
import pe.dracor.sgsao.domain.EstadoObra;
import pe.dracor.sgsao.domain.EstadoPropuesta;
import pe.dracor.sgsao.repository.IncidenciaRepository;
import pe.dracor.sgsao.repository.PropuestaRepository;

/** RF-18: resumen de obras por estado, avance y alertas. */
@Service
public class DashboardService {

    private final ObraService obras;                   // resumen de cada obra
    private final AlertaService alertas;               // vencidas y por vencer
    private final PropuestaRepository propuestas;      // conteo de propuestas
    private final IncidenciaRepository incidencias;    // conteo de incidencias

    // Spring inyecta las dependencias por constructor
    public DashboardService(ObraService obras, AlertaService alertas, PropuestaRepository propuestas,
                            IncidenciaRepository incidencias) {
        this.obras = obras;
        this.alertas = alertas;
        this.propuestas = propuestas;
        this.incidencias = incidencias;
    }

    /** Calcula todos los indicadores que muestra el panel. (RF-18) */
    @Transactional(readOnly = true)
    public PanelResumen resumen() {
        List<ObraResumen> todas = obras.resumenes();   // todas las obras con su avance

        // --- Conteo de obras por estado (inicia en 0 para cada estado) ---
        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (EstadoObra e : EstadoObra.values()) {
            porEstado.put(e.getEtiqueta(), 0L);
        }
        porEstado.put("Retrasada", 0L);                // categoria extra del panel

        long retrasadas = 0;                           // obras con atraso
        double suma = 0;                               // suma de avances de obras activas
        int activas = 0;                               // cantidad de obras activas
        List<ObraResumen> obrasActivas = new ArrayList<>();  // lista corta para el panel

        for (ObraResumen r : todas) {
            // Una obra retrasada se cuenta como "Retrasada" en lugar de su estado
            String clave = r.isRetrasada() ? "Retrasada" : r.getObra().getEstado().getEtiqueta();
            porEstado.put(clave, porEstado.get(clave) + 1);
            if (r.isRetrasada()) {
                retrasadas++;
            }
            // Solo las obras activas entran al promedio de avance
            EstadoObra e = r.getObra().getEstado();
            if (e == EstadoObra.PLANIFICADA || e == EstadoObra.EN_EJECUCION || e == EstadoObra.PARALIZADA) {
                suma += r.getAvance();
                activas++;
                if (obrasActivas.size() < 8) {         // el panel muestra hasta 8
                    obrasActivas.add(r);
                }
            }
        }

        // --- Conteo de propuestas por estado ---
        Map<String, Long> props = new LinkedHashMap<>();
        for (EstadoPropuesta e : EstadoPropuesta.values()) {
            props.put(e.getEtiqueta(), propuestas.countByEstado(e));
        }

        // Promedio de avance redondeado a 1 decimal (0 si no hay obras activas)
        double promedio = activas == 0 ? 0 : Math.round(suma / activas * 10.0) / 10.0;

        // Empaqueta todo en el objeto que usa la vista panel.html
        return new PanelResumen(porEstado, props, todas.size(), retrasadas, alertas.vencidas().size(),
                alertas.porVencer().size(), incidencias.countByEstado(EstadoIncidencia.ABIERTA), promedio, obrasActivas);
    }
}
