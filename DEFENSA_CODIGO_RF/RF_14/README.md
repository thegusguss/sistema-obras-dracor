# RF-14 · Adjuntar evidencias

## Funcionalidad

Adjuntar fotografías o archivos a una obra, actividad o incidencia; las evidencias se anulan, no se eliminan.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`EvidenciaController.java`](CODIGO/web/EvidenciaController.java) | `src/main/java/pe/dracor/sgsao/web/EvidenciaController.java` |
| Servicio | [`AlmacenArchivos.java`](CODIGO/service/AlmacenArchivos.java) | `src/main/java/pe/dracor/sgsao/service/AlmacenArchivos.java` |
| Servicio | [`EvidenciaService.java`](CODIGO/service/EvidenciaService.java) | `src/main/java/pe/dracor/sgsao/service/EvidenciaService.java` |
| Repositorio | [`EvidenciaRepository.java`](CODIGO/repository/EvidenciaRepository.java) | `src/main/java/pe/dracor/sgsao/repository/EvidenciaRepository.java` |
| Entidad | [`Evidencia.java`](CODIGO/domain/Evidencia.java) | `src/main/java/pe/dracor/sgsao/domain/Evidencia.java` |
| Vista | [`detalle.html`](CODIGO/templates/obras/detalle.html) | `src/main/resources/templates/obras/detalle.html` |

## Métodos principales y líneas

**EvidenciaController.java** — `src/main/java/pe/dracor/sgsao/web/EvidenciaController.java`

- línea 32: `subir()` — POST "/subir"
- línea 47: `anular()` — POST "/{id}/anular"
- línea 60: `ver()` — GET "/{id}/ver"

**AlmacenArchivos.java** — `src/main/java/pe/dracor/sgsao/service/AlmacenArchivos.java`

- línea 58: `guardar()`
- línea 115: `cargar()`

**EvidenciaService.java** — `src/main/java/pe/dracor/sgsao/service/EvidenciaService.java`

- línea 45: `deObra()`
- línea 51: `deActividad()`
- línea 57: `obtener()`
- línea 63: `subir()`
- línea 108: `anular()`
- línea 127: `recurso()`

**EvidenciaRepository.java** — `src/main/java/pe/dracor/sgsao/repository/EvidenciaRepository.java`

- línea 11: `findByObraIdOrderByIdDesc()`
- línea 14: `findByActividadIdOrderByIdDesc()`
- línea 17: `findByIncidenciaIdOrderByIdDesc()`

**Evidencia.java** — `src/main/java/pe/dracor/sgsao/domain/Evidencia.java`

- línea 13: declaración: public class Evidencia

**detalle.html** — `src/main/resources/templates/obras/detalle.html`

- línea 122: sección: EVIDENCIAS (RF-14)
- línea 126: formulario → /evidencias/subir
- línea 152: formulario → /evidencias/{id}/anular

## Orden recomendado para localizar el código

1. Controlador: `EvidenciaController.java`
2. Servicio: `AlmacenArchivos.java`, `EvidenciaService.java`
3. Repositorio: `EvidenciaRepository.java`
4. Entidad: `Evidencia.java`
5. Vista: `detalle.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
