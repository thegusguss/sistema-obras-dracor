# RF-13 · Registrar incidencias

## Funcionalidad

Registrar incidencias con tipo, descripción, responsable y estado, y marcarlas como resueltas con su solución.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`IncidenciaController.java`](CODIGO/web/IncidenciaController.java) | `src/main/java/pe/dracor/sgsao/web/IncidenciaController.java` |
| Servicio | [`IncidenciaService.java`](CODIGO/service/IncidenciaService.java) | `src/main/java/pe/dracor/sgsao/service/IncidenciaService.java` |
| Repositorio | [`IncidenciaRepository.java`](CODIGO/repository/IncidenciaRepository.java) | `src/main/java/pe/dracor/sgsao/repository/IncidenciaRepository.java` |
| Entidad | [`EstadoIncidencia.java`](CODIGO/domain/EstadoIncidencia.java) | `src/main/java/pe/dracor/sgsao/domain/EstadoIncidencia.java` |
| Entidad | [`Incidencia.java`](CODIGO/domain/Incidencia.java) | `src/main/java/pe/dracor/sgsao/domain/Incidencia.java` |
| Entidad | [`TipoIncidencia.java`](CODIGO/domain/TipoIncidencia.java) | `src/main/java/pe/dracor/sgsao/domain/TipoIncidencia.java` |
| Vista | [`detalle.html`](CODIGO/templates/obras/detalle.html) | `src/main/resources/templates/obras/detalle.html` |

## Métodos principales y líneas

**IncidenciaController.java** — `src/main/java/pe/dracor/sgsao/web/IncidenciaController.java`

- línea 31: `registrar()` — POST "/registrar"
- línea 43: `resolver()` — POST "/{id}/resolver"

**IncidenciaService.java** — `src/main/java/pe/dracor/sgsao/service/IncidenciaService.java`

- línea 37: `deObra()`
- línea 43: `obtener()`
- línea 49: `registrar()`
- línea 85: `resolver()`

**IncidenciaRepository.java** — `src/main/java/pe/dracor/sgsao/repository/IncidenciaRepository.java`

- línea 11: `findByObraIdOrderByIdDesc()`
- línea 14: `countByObraIdAndEstado()`
- línea 17: `countByEstado()`

**EstadoIncidencia.java** — `src/main/java/pe/dracor/sgsao/domain/EstadoIncidencia.java`

- línea 4: declaración: public enum EstadoIncidencia

**Incidencia.java** — `src/main/java/pe/dracor/sgsao/domain/Incidencia.java`

- línea 13: declaración: public class Incidencia

**TipoIncidencia.java** — `src/main/java/pe/dracor/sgsao/domain/TipoIncidencia.java`

- línea 4: declaración: public enum TipoIncidencia

**detalle.html** — `src/main/resources/templates/obras/detalle.html`

- línea 79: sección: INCIDENCIAS (RF-13)
- línea 83: formulario → /incidencias/registrar
- línea 109: formulario → /incidencias/{id}/resolver

## Orden recomendado para localizar el código

1. Controlador: `IncidenciaController.java`
2. Servicio: `IncidenciaService.java`
3. Repositorio: `IncidenciaRepository.java`
4. Entidad: `EstadoIncidencia.java`, `Incidencia.java`, `TipoIncidencia.java`
5. Vista: `detalle.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
