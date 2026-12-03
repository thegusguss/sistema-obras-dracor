# RF-04 · Registrar requerimientos

## Funcionalidad

Registrar el requerimiento con entidad, descripción, Términos de Referencia adjuntos, origen, fecha de recepción y fecha límite.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`RequerimientoController.java`](CODIGO/web/RequerimientoController.java) | `src/main/java/pe/dracor/sgsao/web/RequerimientoController.java` |
| Servicio | [`RequerimientoService.java`](CODIGO/service/RequerimientoService.java) | `src/main/java/pe/dracor/sgsao/service/RequerimientoService.java` |
| Repositorio | [`ClienteRepository.java`](CODIGO/repository/ClienteRepository.java) | `src/main/java/pe/dracor/sgsao/repository/ClienteRepository.java` |
| Repositorio | [`RequerimientoRepository.java`](CODIGO/repository/RequerimientoRepository.java) | `src/main/java/pe/dracor/sgsao/repository/RequerimientoRepository.java` |
| Entidad | [`Cliente.java`](CODIGO/domain/Cliente.java) | `src/main/java/pe/dracor/sgsao/domain/Cliente.java` |
| Entidad | [`OrigenRequerimiento.java`](CODIGO/domain/OrigenRequerimiento.java) | `src/main/java/pe/dracor/sgsao/domain/OrigenRequerimiento.java` |
| Entidad | [`Requerimiento.java`](CODIGO/domain/Requerimiento.java) | `src/main/java/pe/dracor/sgsao/domain/Requerimiento.java` |
| Vista | [`detalle.html`](CODIGO/templates/requerimientos/detalle.html) | `src/main/resources/templates/requerimientos/detalle.html` |
| Vista | [`form.html`](CODIGO/templates/requerimientos/form.html) | `src/main/resources/templates/requerimientos/form.html` |
| Vista | [`lista.html`](CODIGO/templates/requerimientos/lista.html) | `src/main/resources/templates/requerimientos/lista.html` |

## Métodos principales y líneas

**RequerimientoController.java** — `src/main/java/pe/dracor/sgsao/web/RequerimientoController.java`

- línea 41: `lista()`
- línea 48: `nuevo()` — GET "/nuevo"
- línea 56: `detalle()` — GET "/{id}"
- línea 66: `editar()` — GET "/{id}/editar"
- línea 72: `guardar()` — POST "/guardar"
- línea 84: `formulario()`

**RequerimientoService.java** — `src/main/java/pe/dracor/sgsao/service/RequerimientoService.java`

- línea 30: `listar()`
- línea 36: `obtener()`
- línea 42: `guardar()`

**ClienteRepository.java** — `src/main/java/pe/dracor/sgsao/repository/ClienteRepository.java`

- línea 11: `existsByRuc()`
- línea 14: `existsByRucAndIdNot()`
- línea 17: `findAllByOrderByRazonSocialAsc()`
- línea 20: `findByActivoTrueOrderByRazonSocialAsc()`
- línea 23: `findByRazonSocialContainingIgnoreCaseOrRucContainingOrderByRazonSocialAsc()`

**RequerimientoRepository.java** — `src/main/java/pe/dracor/sgsao/repository/RequerimientoRepository.java`

- línea 11: `findAllByOrderByFechaRecepcionDescIdDesc()`
- línea 14: `findByClienteIdOrderByFechaRecepcionDesc()`

**Cliente.java** — `src/main/java/pe/dracor/sgsao/domain/Cliente.java`

- línea 13: declaración: public class Cliente

**OrigenRequerimiento.java** — `src/main/java/pe/dracor/sgsao/domain/OrigenRequerimiento.java`

- línea 4: declaración: public enum OrigenRequerimiento

**Requerimiento.java** — `src/main/java/pe/dracor/sgsao/domain/Requerimiento.java`

- línea 13: declaración: public class Requerimiento

**detalle.html** — `src/main/resources/templates/requerimientos/detalle.html`

- (sin métodos propios)

**form.html** — `src/main/resources/templates/requerimientos/form.html`

- línea 10: formulario → /requerimientos/guardar

**lista.html** — `src/main/resources/templates/requerimientos/lista.html`

- (sin métodos propios)

## Orden recomendado para localizar el código

1. Controlador: `RequerimientoController.java`
2. Servicio: `RequerimientoService.java`
3. Repositorio: `ClienteRepository.java`, `RequerimientoRepository.java`
4. Entidad: `Cliente.java`, `OrigenRequerimiento.java`, `Requerimiento.java`
5. Vista: `detalle.html`, `form.html`, `lista.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
