# RF-11 · Registrar avance de actividades

## Funcionalidad

Registrar el porcentaje de avance con fecha y observación; exigir el motivo si el avance disminuye.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`AvanceController.java`](CODIGO/web/AvanceController.java) | `src/main/java/pe/dracor/sgsao/web/AvanceController.java` |
| Servicio | [`AvanceService.java`](CODIGO/service/AvanceService.java) | `src/main/java/pe/dracor/sgsao/service/AvanceService.java` |
| Repositorio | [`ActividadRepository.java`](CODIGO/repository/ActividadRepository.java) | `src/main/java/pe/dracor/sgsao/repository/ActividadRepository.java` |
| Repositorio | [`AvanceActividadRepository.java`](CODIGO/repository/AvanceActividadRepository.java) | `src/main/java/pe/dracor/sgsao/repository/AvanceActividadRepository.java` |
| Entidad | [`Actividad.java`](CODIGO/domain/Actividad.java) | `src/main/java/pe/dracor/sgsao/domain/Actividad.java` |
| Entidad | [`AvanceActividad.java`](CODIGO/domain/AvanceActividad.java) | `src/main/java/pe/dracor/sgsao/domain/AvanceActividad.java` |
| Vista | [`form.html`](CODIGO/templates/avances/form.html) | `src/main/resources/templates/avances/form.html` |
| Vista | [`ui.html`](CODIGO/templates/fragments/ui.html) | `src/main/resources/templates/fragments/ui.html` |
| Vista | [`detalle.html`](CODIGO/templates/obras/detalle.html) | `src/main/resources/templates/obras/detalle.html` |

## Métodos principales y líneas

**AvanceController.java** — `src/main/java/pe/dracor/sgsao/web/AvanceController.java`

- línea 34: `formulario()` — GET "/actividad/{id}"
- línea 44: `registrar()` — POST "/actividad/{id}"

**AvanceService.java** — `src/main/java/pe/dracor/sgsao/service/AvanceService.java`

- línea 38: `deActividad()`
- línea 44: `registrar()`

**ActividadRepository.java** — `src/main/java/pe/dracor/sgsao/repository/ActividadRepository.java`

- línea 17: `findByObraIdOrderByFechaInicioAscIdAsc()`
- línea 20: `countByObraId()`

**AvanceActividadRepository.java** — `src/main/java/pe/dracor/sgsao/repository/AvanceActividadRepository.java`

- línea 11: `findByActividadIdOrderByFechaRegistroDescIdDesc()`

**Actividad.java** — `src/main/java/pe/dracor/sgsao/domain/Actividad.java`

- línea 13: declaración: public class Actividad

**AvanceActividad.java** — `src/main/java/pe/dracor/sgsao/domain/AvanceActividad.java`

- línea 13: declaración: public class AvanceActividad

**form.html** — `src/main/resources/templates/avances/form.html`

- línea 12: formulario → /avances/actividad/{id}

**ui.html** — `src/main/resources/templates/fragments/ui.html`

- línea 5: fragmento barra(v, color)
- línea 9: fragmento estado(texto, badge)

**detalle.html** — `src/main/resources/templates/obras/detalle.html`

- línea 45: sección: ACTIVIDADES (RF-10 actividades, RF-11 avance)
- línea 67: formulario → /actividades/{id}/justificar

## Orden recomendado para localizar el código

1. Controlador: `AvanceController.java`
2. Servicio: `AvanceService.java`
3. Repositorio: `ActividadRepository.java`, `AvanceActividadRepository.java`
4. Entidad: `Actividad.java`, `AvanceActividad.java`
5. Vista: `form.html`, `ui.html`, `detalle.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
