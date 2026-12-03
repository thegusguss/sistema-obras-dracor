# RF-12 · Calcular avance de obra

## Funcionalidad

Calcular el avance como promedio ponderado por el peso de las actividades y actualizar el estado de la obra.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`ObraController.java`](CODIGO/web/ObraController.java) | `src/main/java/pe/dracor/sgsao/web/ObraController.java` |
| Servicio | [`ObraResumen.java`](CODIGO/service/ObraResumen.java) | `src/main/java/pe/dracor/sgsao/service/ObraResumen.java` |
| Servicio | [`ObraService.java`](CODIGO/service/ObraService.java) | `src/main/java/pe/dracor/sgsao/service/ObraService.java` |
| Repositorio | [`ActividadRepository.java`](CODIGO/repository/ActividadRepository.java) | `src/main/java/pe/dracor/sgsao/repository/ActividadRepository.java` |
| Repositorio | [`ObraRepository.java`](CODIGO/repository/ObraRepository.java) | `src/main/java/pe/dracor/sgsao/repository/ObraRepository.java` |
| Entidad | [`Actividad.java`](CODIGO/domain/Actividad.java) | `src/main/java/pe/dracor/sgsao/domain/Actividad.java` |
| Entidad | [`EstadoObra.java`](CODIGO/domain/EstadoObra.java) | `src/main/java/pe/dracor/sgsao/domain/EstadoObra.java` |
| Entidad | [`Obra.java`](CODIGO/domain/Obra.java) | `src/main/java/pe/dracor/sgsao/domain/Obra.java` |
| Vista | [`ui.html`](CODIGO/templates/fragments/ui.html) | `src/main/resources/templates/fragments/ui.html` |
| Vista | [`detalle.html`](CODIGO/templates/obras/detalle.html) | `src/main/resources/templates/obras/detalle.html` |
| Vista | [`lista.html`](CODIGO/templates/obras/lista.html) | `src/main/resources/templates/obras/lista.html` |

## Métodos principales y líneas

**ObraController.java** — `src/main/java/pe/dracor/sgsao/web/ObraController.java`

- línea 96: `detalle()` — GET "/{id}"

**ObraResumen.java** — `src/main/java/pe/dracor/sgsao/service/ObraResumen.java`

- línea 6: declaración: public class ObraResumen

**ObraService.java** — `src/main/java/pe/dracor/sgsao/service/ObraService.java`

- línea 79: `resumenes()`
- línea 90: `resumen()`
- línea 95: `resumen()`
- línea 113: `promedio()`
- línea 129: `calcularAvance()`
- línea 334: `recalcularEstado()`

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

**Actividad.java** — `src/main/java/pe/dracor/sgsao/domain/Actividad.java`

- línea 13: declaración: public class Actividad

**EstadoObra.java** — `src/main/java/pe/dracor/sgsao/domain/EstadoObra.java`

- línea 4: declaración: public enum EstadoObra

**Obra.java** — `src/main/java/pe/dracor/sgsao/domain/Obra.java`

- línea 13: declaración: public class Obra

**ui.html** — `src/main/resources/templates/fragments/ui.html`

- línea 5: fragmento barra(v, color)
- línea 9: fragmento estado(texto, badge)

**detalle.html** — `src/main/resources/templates/obras/detalle.html`

- línea 25: sección: Indicadores: estado, avance ponderado y vencidas (RF-12)

**lista.html** — `src/main/resources/templates/obras/lista.html`

- (sin métodos propios)

## Orden recomendado para localizar el código

1. Controlador: `ObraController.java`
2. Servicio: `ObraResumen.java`, `ObraService.java`
3. Repositorio: `ActividadRepository.java`, `ObraRepository.java`
4. Entidad: `Actividad.java`, `EstadoObra.java`, `Obra.java`
5. Vista: `ui.html`, `detalle.html`, `lista.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
