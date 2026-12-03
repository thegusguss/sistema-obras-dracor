# RF-09 · Registrar obras

## Funcionalidad

Registrar la obra a partir de una propuesta aceptada o de una orden de servicio o contrato, con fechas previstas y estado.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`ObraController.java`](CODIGO/web/ObraController.java) | `src/main/java/pe/dracor/sgsao/web/ObraController.java` |
| Servicio | [`ObraService.java`](CODIGO/service/ObraService.java) | `src/main/java/pe/dracor/sgsao/service/ObraService.java` |
| Repositorio | [`ClienteRepository.java`](CODIGO/repository/ClienteRepository.java) | `src/main/java/pe/dracor/sgsao/repository/ClienteRepository.java` |
| Repositorio | [`ObraRepository.java`](CODIGO/repository/ObraRepository.java) | `src/main/java/pe/dracor/sgsao/repository/ObraRepository.java` |
| Repositorio | [`PropuestaRepository.java`](CODIGO/repository/PropuestaRepository.java) | `src/main/java/pe/dracor/sgsao/repository/PropuestaRepository.java` |
| Entidad | [`EstadoObra.java`](CODIGO/domain/EstadoObra.java) | `src/main/java/pe/dracor/sgsao/domain/EstadoObra.java` |
| Entidad | [`Obra.java`](CODIGO/domain/Obra.java) | `src/main/java/pe/dracor/sgsao/domain/Obra.java` |
| Entidad | [`OrigenObra.java`](CODIGO/domain/OrigenObra.java) | `src/main/java/pe/dracor/sgsao/domain/OrigenObra.java` |
| Vista | [`detalle.html`](CODIGO/templates/obras/detalle.html) | `src/main/resources/templates/obras/detalle.html` |
| Vista | [`form.html`](CODIGO/templates/obras/form.html) | `src/main/resources/templates/obras/form.html` |
| Vista | [`lista.html`](CODIGO/templates/obras/lista.html) | `src/main/resources/templates/obras/lista.html` |

## Métodos principales y líneas

**ObraController.java** — `src/main/java/pe/dracor/sgsao/web/ObraController.java`

- línea 61: `lista()`
- línea 68: `nueva()` — GET "/nueva"
- línea 77: `editar()` — GET "/{id}/editar"
- línea 83: `guardar()` — POST "/guardar"
- línea 96: `detalle()` — GET "/{id}"
- línea 116: `estado()` — POST "/{id}/estado"
- línea 141: `formulario()`

**ObraService.java** — `src/main/java/pe/dracor/sgsao/service/ObraService.java`

- línea 67: `obtener()`
- línea 73: `todas()`
- línea 135: `sugerirCodigo()`
- línea 148: `siguientesEstados()`
- línea 156: `guardar()`
- línea 246: `cambiarEstado()`

**ClienteRepository.java** — `src/main/java/pe/dracor/sgsao/repository/ClienteRepository.java`

- línea 11: `existsByRuc()`
- línea 14: `existsByRucAndIdNot()`
- línea 17: `findAllByOrderByRazonSocialAsc()`
- línea 20: `findByActivoTrueOrderByRazonSocialAsc()`
- línea 23: `findByRazonSocialContainingIgnoreCaseOrRucContainingOrderByRazonSocialAsc()`

**ObraRepository.java** — `src/main/java/pe/dracor/sgsao/repository/ObraRepository.java`

- línea 11: `existsByCodigo()`
- línea 14: `existsByCodigoAndIdNot()`
- línea 17: `findAllByOrderByIdDesc()`
- línea 20: `findByEstadoOrderByIdDesc()`
- línea 23: `countByEstado()`
- línea 26: `existsByPropuestaId()`

**PropuestaRepository.java** — `src/main/java/pe/dracor/sgsao/repository/PropuestaRepository.java`

- línea 11: `findAllByOrderByIdDesc()`
- línea 14: `findByEstadoOrderByIdDesc()`
- línea 17: `findByRequerimientoIdOrderByIdDesc()`
- línea 20: `countByEstado()`

**EstadoObra.java** — `src/main/java/pe/dracor/sgsao/domain/EstadoObra.java`

- línea 4: declaración: public enum EstadoObra

**Obra.java** — `src/main/java/pe/dracor/sgsao/domain/Obra.java`

- línea 13: declaración: public class Obra

**OrigenObra.java** — `src/main/java/pe/dracor/sgsao/domain/OrigenObra.java`

- línea 4: declaración: public enum OrigenObra

**detalle.html** — `src/main/resources/templates/obras/detalle.html`

- línea 7: sección: Cabecera: codigo, nombre y botones para cambiar el estado (RF-09)
- línea 18: formulario → /obras/{id}/estado

**form.html** — `src/main/resources/templates/obras/form.html`

- línea 10: formulario → /obras/guardar

**lista.html** — `src/main/resources/templates/obras/lista.html`

- (sin métodos propios)

## Orden recomendado para localizar el código

1. Controlador: `ObraController.java`
2. Servicio: `ObraService.java`
3. Repositorio: `ClienteRepository.java`, `ObraRepository.java`, `PropuestaRepository.java`
4. Entidad: `EstadoObra.java`, `Obra.java`, `OrigenObra.java`
5. Vista: `detalle.html`, `form.html`, `lista.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
