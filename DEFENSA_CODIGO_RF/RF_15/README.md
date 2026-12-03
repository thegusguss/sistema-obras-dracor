# RF-15 · Consultar historial

## Funcionalidad

Consultar el historial de avances, cambios de estado y modificaciones con usuario, fecha y hora.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`AuditoriaController.java`](CODIGO/web/AuditoriaController.java) | `src/main/java/pe/dracor/sgsao/web/AuditoriaController.java` |
| Servicio | [`HistorialService.java`](CODIGO/service/HistorialService.java) | `src/main/java/pe/dracor/sgsao/service/HistorialService.java` |
| Repositorio | [`HistorialActualizacionRepository.java`](CODIGO/repository/HistorialActualizacionRepository.java) | `src/main/java/pe/dracor/sgsao/repository/HistorialActualizacionRepository.java` |
| Entidad | [`HistorialActualizacion.java`](CODIGO/domain/HistorialActualizacion.java) | `src/main/java/pe/dracor/sgsao/domain/HistorialActualizacion.java` |
| Vista | [`auditoria.html`](CODIGO/templates/auditoria.html) | `src/main/resources/templates/auditoria.html` |
| Vista | [`detalle.html`](CODIGO/templates/obras/detalle.html) | `src/main/resources/templates/obras/detalle.html` |

## Métodos principales y líneas

**AuditoriaController.java** — `src/main/java/pe/dracor/sgsao/web/AuditoriaController.java`

- línea 25: `historial()`

**HistorialService.java** — `src/main/java/pe/dracor/sgsao/service/HistorialService.java`

- línea 28: `registrar()`
- línea 43: `deObra()`
- línea 49: `ultimos()`

**HistorialActualizacionRepository.java** — `src/main/java/pe/dracor/sgsao/repository/HistorialActualizacionRepository.java`

- línea 11: `findByObraIdOrderByFechaHoraDescIdDesc()`
- línea 14: `findTop200ByOrderByFechaHoraDescIdDesc()`
- línea 17: `findTop200ByEntidadOrderByFechaHoraDescIdDesc()`

**HistorialActualizacion.java** — `src/main/java/pe/dracor/sgsao/domain/HistorialActualizacion.java`

- línea 13: declaración: public class HistorialActualizacion

**auditoria.html** — `src/main/resources/templates/auditoria.html`

- línea 9: formulario → /auditoria

**detalle.html** — `src/main/resources/templates/obras/detalle.html`

- línea 210: sección: HISTORIAL DE LA OBRA (RF-15)

## Orden recomendado para localizar el código

1. Controlador: `AuditoriaController.java`
2. Servicio: `HistorialService.java`
3. Repositorio: `HistorialActualizacionRepository.java`
4. Entidad: `HistorialActualizacion.java`
5. Vista: `auditoria.html`, `detalle.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
