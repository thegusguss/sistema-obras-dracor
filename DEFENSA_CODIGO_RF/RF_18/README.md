# RF-18 · Consultar panel de obras

## Funcionalidad

Mostrar indicadores de obras por estado, avance promedio, retrasos, incidencias y alertas.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`PanelController.java`](CODIGO/web/PanelController.java) | `src/main/java/pe/dracor/sgsao/web/PanelController.java` |
| Servicio | [`AlertaService.java`](CODIGO/service/AlertaService.java) | `src/main/java/pe/dracor/sgsao/service/AlertaService.java` |
| Servicio | [`DashboardService.java`](CODIGO/service/DashboardService.java) | `src/main/java/pe/dracor/sgsao/service/DashboardService.java` |
| Servicio | [`ObraResumen.java`](CODIGO/service/ObraResumen.java) | `src/main/java/pe/dracor/sgsao/service/ObraResumen.java` |
| Servicio | [`ObraService.java`](CODIGO/service/ObraService.java) | `src/main/java/pe/dracor/sgsao/service/ObraService.java` |
| Servicio | [`PanelResumen.java`](CODIGO/service/PanelResumen.java) | `src/main/java/pe/dracor/sgsao/service/PanelResumen.java` |
| Repositorio | [`IncidenciaRepository.java`](CODIGO/repository/IncidenciaRepository.java) | `src/main/java/pe/dracor/sgsao/repository/IncidenciaRepository.java` |
| Repositorio | [`PropuestaRepository.java`](CODIGO/repository/PropuestaRepository.java) | `src/main/java/pe/dracor/sgsao/repository/PropuestaRepository.java` |
| Vista | [`ui.html`](CODIGO/templates/fragments/ui.html) | `src/main/resources/templates/fragments/ui.html` |
| Vista | [`panel.html`](CODIGO/templates/panel.html) | `src/main/resources/templates/panel.html` |

## Métodos principales y líneas

**PanelController.java** — `src/main/java/pe/dracor/sgsao/web/PanelController.java`

- línea 22: `panel()` — GET {"/", "/panel"}

**AlertaService.java** — `src/main/java/pe/dracor/sgsao/service/AlertaService.java`

- línea 51: `vencidas()`
- línea 63: `porVencer()`

**DashboardService.java** — `src/main/java/pe/dracor/sgsao/service/DashboardService.java`

- línea 35: `resumen()`

**ObraResumen.java** — `src/main/java/pe/dracor/sgsao/service/ObraResumen.java`

- línea 6: declaración: public class ObraResumen

**ObraService.java** — `src/main/java/pe/dracor/sgsao/service/ObraService.java`

- línea 79: `resumenes()`
- línea 90: `resumen()`
- línea 95: `resumen()`

**PanelResumen.java** — `src/main/java/pe/dracor/sgsao/service/PanelResumen.java`

- línea 7: declaración: public class PanelResumen

**IncidenciaRepository.java** — `src/main/java/pe/dracor/sgsao/repository/IncidenciaRepository.java`

- línea 11: `findByObraIdOrderByIdDesc()`
- línea 14: `countByObraIdAndEstado()`
- línea 17: `countByEstado()`

**PropuestaRepository.java** — `src/main/java/pe/dracor/sgsao/repository/PropuestaRepository.java`

- línea 11: `findAllByOrderByIdDesc()`
- línea 14: `findByEstadoOrderByIdDesc()`
- línea 17: `findByRequerimientoIdOrderByIdDesc()`
- línea 20: `countByEstado()`

**ui.html** — `src/main/resources/templates/fragments/ui.html`

- línea 5: fragmento barra(v, color)
- línea 9: fragmento estado(texto, badge)

**panel.html** — `src/main/resources/templates/panel.html`

- línea 10: sección: Indicadores principales (RF-18)
- línea 19: sección: Obras por estado (RF-18)

## Orden recomendado para localizar el código

1. Controlador: `PanelController.java`
2. Servicio: `AlertaService.java`, `DashboardService.java`, `ObraResumen.java`, `ObraService.java`, `PanelResumen.java`
3. Repositorio: `IncidenciaRepository.java`, `PropuestaRepository.java`
4. Vista: `ui.html`, `panel.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
