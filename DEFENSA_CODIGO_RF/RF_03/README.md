# RF-03 · Gestionar clientes

## Funcionalidad

Registrar, editar y consultar clientes o entidades con su RUC único y datos de contacto.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`ClienteController.java`](CODIGO/web/ClienteController.java) | `src/main/java/pe/dracor/sgsao/web/ClienteController.java` |
| Servicio | [`ClienteService.java`](CODIGO/service/ClienteService.java) | `src/main/java/pe/dracor/sgsao/service/ClienteService.java` |
| Repositorio | [`ClienteRepository.java`](CODIGO/repository/ClienteRepository.java) | `src/main/java/pe/dracor/sgsao/repository/ClienteRepository.java` |
| Entidad | [`Cliente.java`](CODIGO/domain/Cliente.java) | `src/main/java/pe/dracor/sgsao/domain/Cliente.java` |
| Entidad | [`TipoCliente.java`](CODIGO/domain/TipoCliente.java) | `src/main/java/pe/dracor/sgsao/domain/TipoCliente.java` |
| Vista | [`form.html`](CODIGO/templates/clientes/form.html) | `src/main/resources/templates/clientes/form.html` |
| Vista | [`lista.html`](CODIGO/templates/clientes/lista.html) | `src/main/resources/templates/clientes/lista.html` |

## Métodos principales y líneas

**ClienteController.java** — `src/main/java/pe/dracor/sgsao/web/ClienteController.java`

- línea 32: `lista()`
- línea 40: `nuevo()` — GET "/nuevo"
- línea 48: `editar()` — GET "/{id}/editar"
- línea 54: `guardar()` — POST "/guardar"
- línea 67: `estado()` — POST "/{id}/estado"
- línea 74: `formulario()`

**ClienteService.java** — `src/main/java/pe/dracor/sgsao/service/ClienteService.java`

- línea 24: `listar()`
- línea 34: `activos()`
- línea 40: `obtener()`
- línea 46: `guardar()`
- línea 88: `cambiarEstado()`
- línea 97: `limpiar()`

**ClienteRepository.java** — `src/main/java/pe/dracor/sgsao/repository/ClienteRepository.java`

- línea 11: `existsByRuc()`
- línea 14: `existsByRucAndIdNot()`
- línea 17: `findAllByOrderByRazonSocialAsc()`
- línea 20: `findByActivoTrueOrderByRazonSocialAsc()`
- línea 23: `findByRazonSocialContainingIgnoreCaseOrRucContainingOrderByRazonSocialAsc()`

**Cliente.java** — `src/main/java/pe/dracor/sgsao/domain/Cliente.java`

- línea 13: declaración: public class Cliente

**TipoCliente.java** — `src/main/java/pe/dracor/sgsao/domain/TipoCliente.java`

- línea 4: declaración: public enum TipoCliente

**form.html** — `src/main/resources/templates/clientes/form.html`

- línea 10: formulario → /clientes/guardar

**lista.html** — `src/main/resources/templates/clientes/lista.html`

- línea 11: formulario → /clientes
- línea 27: formulario → /clientes/{id}/estado

## Orden recomendado para localizar el código

1. Controlador: `ClienteController.java`
2. Servicio: `ClienteService.java`
3. Repositorio: `ClienteRepository.java`
4. Entidad: `Cliente.java`, `TipoCliente.java`
5. Vista: `form.html`, `lista.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
