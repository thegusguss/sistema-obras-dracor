package pe.dracor.sgsao.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.dracor.sgsao.domain.Actividad;
import pe.dracor.sgsao.repository.ActividadRepository;

/** RF-16: actividades vencidas y por vencer (RN-12 y RN-13). */
@Service
public class AlertaService {

    /** Actividad con los dias de atraso (vencidas) o los dias que faltan (por vencer). */
    public static class AlertaActividad {
        private final Actividad actividad;     // actividad en alerta
        private final long dias;               // dias de atraso o dias restantes

        public AlertaActividad(Actividad actividad, long dias) {
            this.actividad = actividad;
            this.dias = dias;
        }

        public Actividad getActividad() {
            return actividad;
        }

        public long getDias() {
            return dias;
        }
    }

    private final ActividadRepository actividades;     // consultas de vencidas/por vencer
    private final int diasPrevios;                     // anticipacion para "por vencer"

    // Lee los dias de anticipacion desde application.properties (por defecto 3)
    public AlertaService(ActividadRepository actividades, @Value("${dracor.alertas.dias-previos:3}") int diasPrevios) {
        this.actividades = actividades;
        this.diasPrevios = diasPrevios;
    }

    public int getDiasPrevios() {
        return diasPrevios;
    }

    // RN-12: actividades cuya fecha fin ya paso sin llegar al 100 % (RF-16)
    @Transactional(readOnly = true)
    public List<AlertaActividad> vencidas() {
        LocalDate hoy = LocalDate.now();
        List<AlertaActividad> lista = new ArrayList<>();
        for (Actividad a : actividades.findVencidas(hoy)) {
            // dias de atraso = desde la fecha fin hasta hoy
            lista.add(new AlertaActividad(a, ChronoUnit.DAYS.between(a.getFechaFin(), hoy)));
        }
        return lista;
    }

    // RN-13: actividades que vencen dentro de los proximos "diasPrevios" dias (RF-16)
    @Transactional(readOnly = true)
    public List<AlertaActividad> porVencer() {
        LocalDate hoy = LocalDate.now();
        List<AlertaActividad> lista = new ArrayList<>();
        for (Actividad a : actividades.findPorVencer(hoy, hoy.plusDays(diasPrevios))) {
            // dias que faltan = desde hoy hasta la fecha fin
            lista.add(new AlertaActividad(a, ChronoUnit.DAYS.between(hoy, a.getFechaFin())));
        }
        return lista;
    }
}
