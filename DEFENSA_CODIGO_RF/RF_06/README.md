# RF-06 · Registrar respuestas y observaciones

## Funcionalidad

Registrar la respuesta, las observaciones y las fechas de la entidad sobre una propuesta.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`PropuestaController.java`](CODIGO/web/PropuestaController.java) | `src/main/java/pe/dracor/sgsao/web/PropuestaController.java` |
| Servicio | [`PropuestaService.java`](CODIGO/service/PropuestaService.java) | `src/main/java/pe/dracor/sgsao/service/PropuestaService.java` |
| Repositorio | [`PropuestaRepository.java`](CODIGO/repository/PropuestaRepository.java) | `src/main/java/pe/dracor/sgsao/repository/PropuestaRepository.java` |
| Repositorio | [`RespuestaPropuestaRepository.java`](CODIGO/repository/RespuestaPropuestaRepository.java) | `src/main/java/pe/dracor/sgsao/repository/RespuestaPropuestaRepository.java` |
| Entidad | [`EstadoPropuesta.java`](CODIGO/domain/EstadoPropuesta.java) | `src/main/java/pe/dracor/sgsao/domain/EstadoPropuesta.java` |
| Entidad | [`Propuesta.java`](CODIGO/domain/Propuesta.java) | `src/main/java/pe/dracor/sgsao/domain/Propuesta.java` |
| Entidad | [`RespuestaPropuesta.java`](CODIGO/domain/RespuestaPropuesta.java) | `src/main/java/pe/dracor/sgsao/domain/RespuestaPropuesta.java` |
| Entidad | [`TipoRespuesta.java`](CODIGO/domain/TipoRespuesta.java) | `src/main/java/pe/dracor/sgsao/domain/TipoRespuesta.java` |
| Vista | [`detalle.html`](CODIGO/templates/propuestas/detalle.html) | `src/main/resources/templates/propuestas/detalle.html` |

## Métodos principales y líneas

**PropuestaController.java** — `src/main/java/pe/dracor/sgsao/web/PropuestaController.java`

- línea 60: `detalle()` — GET "/{id}"
- línea 106: `respuesta()` — POST "/{id}/respuesta"

**PropuestaService.java** — `src/main/java/pe/dracor/sgsao/service/PropuestaService.java`

- línea 85: `respuestasDe()`
- línea 156: `registrarRespuesta()`

**PropuestaRepository.java** — `src/main/java/pe/dracor/sgsao/repository/PropuestaRepository.java`

- línea 11: `findAllByOrderByIdDesc()`
- línea 14: `findByEstadoOrderByIdDesc()`
- línea 17: `findByRequerimientoIdOrderByIdDesc()`
- línea 20: `countByEstado()`

**RespuestaPropuestaRepository.java** — `src/main/java/pe/dracor/sgsao/repository/RespuestaPropuestaRepository.java`

- línea 11: `findByPropuestaIdOrderByFechaDescIdDesc()`

**EstadoPropuesta.java** — `src/main/java/pe/dracor/sgsao/domain/EstadoPropuesta.java`

- línea 4: declaración: public enum EstadoPropuesta

**Propuesta.java** — `src/main/java/pe/dracor/sgsao/domain/Propuesta.java`

- línea 13: declaración: public class Propuesta

**RespuestaPropuesta.java** — `src/main/java/pe/dracor/sgsao/domain/RespuestaPropuesta.java`

- línea 13: declaración: public class RespuestaPropuesta

**TipoRespuesta.java** — `src/main/java/pe/dracor/sgsao/domain/TipoRespuesta.java`

- línea 4: declaración: public enum TipoRespuesta

**detalle.html** — `src/main/resources/templates/propuestas/detalle.html`

- línea 20: sección: Datos y cambio de estado (RF-05) | respuestas del cliente (RF-06)
- línea 29: formulario → /propuestas/{id}/estado
- línea 37: formulario → /propuestas/{id}/respuesta

## Orden recomendado para localizar el código

1. Controlador: `PropuestaController.java`
2. Servicio: `PropuestaService.java`
3. Repositorio: `PropuestaRepository.java`, `RespuestaPropuestaRepository.java`
4. Entidad: `EstadoPropuesta.java`, `Propuesta.java`, `RespuestaPropuesta.java`, `TipoRespuesta.java`
5. Vista: `detalle.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
