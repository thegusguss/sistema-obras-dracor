# RF-10 · Planificar actividades y responsables

## Funcionalidad

Registrar las actividades con responsable, fechas previstas y peso; reasignar responsables y justificar actividades.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`ActividadController.java`](CODIGO/web/ActividadController.java) | `src/main/java/pe/dracor/sgsao/web/ActividadController.java` |
| Servicio | [`ActividadService.java`](CODIGO/service/ActividadService.java) | `src/main/java/pe/dracor/sgsao/service/ActividadService.java` |
| Repositorio | [`ActividadRepository.java`](CODIGO/repository/ActividadRepository.java) | `src/main/java/pe/dracor/sgsao/repository/ActividadRepository.java` |
| Repositorio | [`ObraRepository.java`](CODIGO/repository/ObraRepository.java) | `src/main/java/pe/dracor/sgsao/repository/ObraRepository.java` |
| Repositorio | [`UsuarioRepository.java`](CODIGO/repository/UsuarioRepository.java) | `src/main/java/pe/dracor/sgsao/repository/UsuarioRepository.java` |
| Entidad | [`Actividad.java`](CODIGO/domain/Actividad.java) | `src/main/java/pe/dracor/sgsao/domain/Actividad.java` |
| Vista | [`form.html`](CODIGO/templates/actividades/form.html) | `src/main/resources/templates/actividades/form.html` |
| Vista | [`detalle.html`](CODIGO/templates/obras/detalle.html) | `src/main/resources/templates/obras/detalle.html` |

## Métodos principales y líneas

**ActividadController.java** — `src/main/java/pe/dracor/sgsao/web/ActividadController.java`

- línea 36: `nueva()` — GET "/nueva"
- línea 44: `editar()` — GET "/{id}/editar"
- línea 50: `guardar()` — POST "/guardar"
- línea 65: `reasignar()` — POST "/{id}/reasignar"
- línea 78: `justificar()` — POST "/{id}/justificar"
- línea 90: `formulario()`

**ActividadService.java** — `src/main/java/pe/dracor/sgsao/service/ActividadService.java`

- línea 37: `deObra()`
- línea 43: `obtener()`
- línea 49: `guardar()`
- línea 115: `reasignar()`
- línea 137: `justificar()`

**ActividadRepository.java** — `src/main/java/pe/dracor/sgsao/repository/ActividadRepository.java`

- línea 17: `findByObraIdOrderByFechaInicioAscIdAsc()`
- línea 20: `countByObraId()`

**ObraRepository.java** — `src/main/java/pe/dracor/sgsao/repository/ObraRepository.java`

- línea 11: `existsByCodigo()`
- línea 14: `existsByCodigoAndIdNot()`
- línea 17: `findAllByOrderByIdDesc()`
- línea 20: `findByEstadoOrderByIdDesc()`
- línea 23: `countByEstado()`
- línea 26: `existsByPropuestaId()`

**UsuarioRepository.java** — `src/main/java/pe/dracor/sgsao/repository/UsuarioRepository.java`

- línea 12: `findByUsername()`
- línea 15: `existsByUsername()`
- línea 18: `existsByUsernameAndIdNot()`
- línea 21: `findAllByOrderByApellidosAscNombresAsc()`
- línea 24: `findByActivoTrueOrderByApellidosAscNombresAsc()`

**Actividad.java** — `src/main/java/pe/dracor/sgsao/domain/Actividad.java`

- línea 13: declaración: public class Actividad

**form.html** — `src/main/resources/templates/actividades/form.html`

- línea 10: formulario → /actividades/guardar

**detalle.html** — `src/main/resources/templates/obras/detalle.html`

- línea 45: sección: ACTIVIDADES (RF-10 actividades, RF-11 avance)
- línea 67: formulario → /actividades/{id}/justificar

## Orden recomendado para localizar el código

1. Controlador: `ActividadController.java`
2. Servicio: `ActividadService.java`
3. Repositorio: `ActividadRepository.java`, `ObraRepository.java`, `UsuarioRepository.java`
4. Entidad: `Actividad.java`
5. Vista: `form.html`, `detalle.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
