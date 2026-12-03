# RF-05 · Gestionar propuestas

## Funcionalidad

Registrar la propuesta con monto, fecha de envío y estado (en preparación, pendiente de respuesta, observada, aceptada o rechazada).

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`PropuestaController.java`](CODIGO/web/PropuestaController.java) | `src/main/java/pe/dracor/sgsao/web/PropuestaController.java` |
| Servicio | [`DocumentoService.java`](CODIGO/service/DocumentoService.java) | `src/main/java/pe/dracor/sgsao/service/DocumentoService.java` |
| Servicio | [`PropuestaService.java`](CODIGO/service/PropuestaService.java) | `src/main/java/pe/dracor/sgsao/service/PropuestaService.java` |
| Repositorio | [`PropuestaRepository.java`](CODIGO/repository/PropuestaRepository.java) | `src/main/java/pe/dracor/sgsao/repository/PropuestaRepository.java` |
| Repositorio | [`RequerimientoRepository.java`](CODIGO/repository/RequerimientoRepository.java) | `src/main/java/pe/dracor/sgsao/repository/RequerimientoRepository.java` |
| Entidad | [`EstadoPropuesta.java`](CODIGO/domain/EstadoPropuesta.java) | `src/main/java/pe/dracor/sgsao/domain/EstadoPropuesta.java` |
| Entidad | [`Propuesta.java`](CODIGO/domain/Propuesta.java) | `src/main/java/pe/dracor/sgsao/domain/Propuesta.java` |
| Entidad | [`Requerimiento.java`](CODIGO/domain/Requerimiento.java) | `src/main/java/pe/dracor/sgsao/domain/Requerimiento.java` |
| Vista | [`detalle.html`](CODIGO/templates/propuestas/detalle.html) | `src/main/resources/templates/propuestas/detalle.html` |
| Vista | [`form.html`](CODIGO/templates/propuestas/form.html) | `src/main/resources/templates/propuestas/form.html` |
| Vista | [`lista.html`](CODIGO/templates/propuestas/lista.html) | `src/main/resources/templates/propuestas/lista.html` |

## Métodos principales y líneas

**PropuestaController.java** — `src/main/java/pe/dracor/sgsao/web/PropuestaController.java`

- línea 41: `lista()`
- línea 50: `nueva()` — GET "/nueva"
- línea 60: `detalle()` — GET "/{id}"
- línea 75: `editar()` — GET "/{id}/editar"
- línea 81: `guardar()` — POST "/guardar"
- línea 94: `estado()` — POST "/{id}/estado"
- línea 119: `formulario()`

**DocumentoService.java** — `src/main/java/pe/dracor/sgsao/service/DocumentoService.java`

- línea 215: `obligatoriosFaltantes()`

**PropuestaService.java** — `src/main/java/pe/dracor/sgsao/service/PropuestaService.java`

- línea 61: `listar()`
- línea 67: `porRequerimiento()`
- línea 73: `aceptadas()`
- línea 79: `obtener()`
- línea 91: `siguientesEstados()`
- línea 97: `guardar()`
- línea 129: `cambiarEstado()`

**PropuestaRepository.java** — `src/main/java/pe/dracor/sgsao/repository/PropuestaRepository.java`

- línea 11: `findAllByOrderByIdDesc()`
- línea 14: `findByEstadoOrderByIdDesc()`
- línea 17: `findByRequerimientoIdOrderByIdDesc()`
- línea 20: `countByEstado()`

**RequerimientoRepository.java** — `src/main/java/pe/dracor/sgsao/repository/RequerimientoRepository.java`

- línea 11: `findAllByOrderByFechaRecepcionDescIdDesc()`
- línea 14: `findByClienteIdOrderByFechaRecepcionDesc()`

**EstadoPropuesta.java** — `src/main/java/pe/dracor/sgsao/domain/EstadoPropuesta.java`

- línea 4: declaración: public enum EstadoPropuesta

**Propuesta.java** — `src/main/java/pe/dracor/sgsao/domain/Propuesta.java`

- línea 13: declaración: public class Propuesta

**Requerimiento.java** — `src/main/java/pe/dracor/sgsao/domain/Requerimiento.java`

- línea 13: declaración: public class Requerimiento

**detalle.html** — `src/main/resources/templates/propuestas/detalle.html`

- línea 20: sección: Datos y cambio de estado (RF-05) | respuestas del cliente (RF-06)
- línea 29: formulario → /propuestas/{id}/estado
- línea 37: formulario → /propuestas/{id}/respuesta

**form.html** — `src/main/resources/templates/propuestas/form.html`

- línea 10: formulario → /propuestas/guardar

**lista.html** — `src/main/resources/templates/propuestas/lista.html`

- línea 11: formulario → /propuestas

## Orden recomendado para localizar el código

1. Controlador: `PropuestaController.java`
2. Servicio: `DocumentoService.java`, `PropuestaService.java`
3. Repositorio: `PropuestaRepository.java`, `RequerimientoRepository.java`
4. Entidad: `EstadoPropuesta.java`, `Propuesta.java`, `Requerimiento.java`
5. Vista: `detalle.html`, `form.html`, `lista.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
