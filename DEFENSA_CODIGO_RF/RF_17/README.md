# RF-17 · Registrar cierre y conformidad

## Funcionalidad

Cerrar la obra con su fecha de término tras verificar actividades terminadas o justificadas y la conformidad.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`ObraController.java`](CODIGO/web/ObraController.java) | `src/main/java/pe/dracor/sgsao/web/ObraController.java` |
| Servicio | [`DocumentoService.java`](CODIGO/service/DocumentoService.java) | `src/main/java/pe/dracor/sgsao/service/DocumentoService.java` |
| Servicio | [`ObraService.java`](CODIGO/service/ObraService.java) | `src/main/java/pe/dracor/sgsao/service/ObraService.java` |
| Repositorio | [`DocumentoRepository.java`](CODIGO/repository/DocumentoRepository.java) | `src/main/java/pe/dracor/sgsao/repository/DocumentoRepository.java` |
| Repositorio | [`ObraRepository.java`](CODIGO/repository/ObraRepository.java) | `src/main/java/pe/dracor/sgsao/repository/ObraRepository.java` |
| Entidad | [`EstadoObra.java`](CODIGO/domain/EstadoObra.java) | `src/main/java/pe/dracor/sgsao/domain/EstadoObra.java` |
| Entidad | [`Obra.java`](CODIGO/domain/Obra.java) | `src/main/java/pe/dracor/sgsao/domain/Obra.java` |
| Vista | [`detalle.html`](CODIGO/templates/obras/detalle.html) | `src/main/resources/templates/obras/detalle.html` |

## Métodos principales y líneas

**ObraController.java** — `src/main/java/pe/dracor/sgsao/web/ObraController.java`

- línea 128: `cerrar()` — POST "/{id}/cerrar"

**DocumentoService.java** — `src/main/java/pe/dracor/sgsao/service/DocumentoService.java`

- línea 228: `tieneConformidad()`

**ObraService.java** — `src/main/java/pe/dracor/sgsao/service/ObraService.java`

- línea 271: `pendientesDeCierre()`
- línea 281: `pendientesDeActividades()`
- línea 301: `cerrar()`

**DocumentoRepository.java** — `src/main/java/pe/dracor/sgsao/repository/DocumentoRepository.java`

- línea 26: `existsByObraIdAndTipoConformidadTrueAndAnuladoFalse()`

**ObraRepository.java** — `src/main/java/pe/dracor/sgsao/repository/ObraRepository.java`

- línea 11: `existsByCodigo()`
- línea 14: `existsByCodigoAndIdNot()`
- línea 17: `findAllByOrderByIdDesc()`
- línea 20: `findByEstadoOrderByIdDesc()`
- línea 23: `countByEstado()`
- línea 26: `existsByPropuestaId()`

**EstadoObra.java** — `src/main/java/pe/dracor/sgsao/domain/EstadoObra.java`

- línea 4: declaración: public enum EstadoObra

**Obra.java** — `src/main/java/pe/dracor/sgsao/domain/Obra.java`

- línea 13: declaración: public class Obra

**detalle.html** — `src/main/resources/templates/obras/detalle.html`

- línea 188: sección: CIERRE Y CONFORMIDAD (RF-17)
- línea 201: formulario → /obras/{id}/cerrar

## Orden recomendado para localizar el código

1. Controlador: `ObraController.java`
2. Servicio: `DocumentoService.java`, `ObraService.java`
3. Repositorio: `DocumentoRepository.java`, `ObraRepository.java`
4. Entidad: `EstadoObra.java`, `Obra.java`
5. Vista: `detalle.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
