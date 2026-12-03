# RF-07 · Gestionar documentos

## Funcionalidad

Subir, clasificar por tipo documental, consultar, descargar y anular documentos de requerimientos, propuestas, obras o cierres.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`DocumentoController.java`](CODIGO/web/DocumentoController.java) | `src/main/java/pe/dracor/sgsao/web/DocumentoController.java` |
| Servicio | [`AlmacenArchivos.java`](CODIGO/service/AlmacenArchivos.java) | `src/main/java/pe/dracor/sgsao/service/AlmacenArchivos.java` |
| Servicio | [`DocumentoService.java`](CODIGO/service/DocumentoService.java) | `src/main/java/pe/dracor/sgsao/service/DocumentoService.java` |
| Repositorio | [`DocumentoRepository.java`](CODIGO/repository/DocumentoRepository.java) | `src/main/java/pe/dracor/sgsao/repository/DocumentoRepository.java` |
| Repositorio | [`TipoDocumentoRepository.java`](CODIGO/repository/TipoDocumentoRepository.java) | `src/main/java/pe/dracor/sgsao/repository/TipoDocumentoRepository.java` |
| Entidad | [`Documento.java`](CODIGO/domain/Documento.java) | `src/main/java/pe/dracor/sgsao/domain/Documento.java` |
| Entidad | [`TipoDocumento.java`](CODIGO/domain/TipoDocumento.java) | `src/main/java/pe/dracor/sgsao/domain/TipoDocumento.java` |
| Vista | [`lista.html`](CODIGO/templates/documentos/lista.html) | `src/main/resources/templates/documentos/lista.html` |
| Vista | [`detalle.html`](CODIGO/templates/obras/detalle.html) | `src/main/resources/templates/obras/detalle.html` |
| Vista | [`detalle.html`](CODIGO/templates/propuestas/detalle.html) | `src/main/resources/templates/propuestas/detalle.html` |
| Vista | [`detalle.html`](CODIGO/templates/requerimientos/detalle.html) | `src/main/resources/templates/requerimientos/detalle.html` |

## Métodos principales y líneas

**DocumentoController.java** — `src/main/java/pe/dracor/sgsao/web/DocumentoController.java`

- línea 41: `lista()` — GET "/documentos"
- línea 48: `subir()` — POST "/documentos/subir"
- línea 65: `anular()` — POST "/documentos/{id}/anular"
- línea 78: `descargar()` — GET "/documentos/{id}/descargar"
- línea 147: `tipoPorExtension()`

**AlmacenArchivos.java** — `src/main/java/pe/dracor/sgsao/service/AlmacenArchivos.java`

- línea 58: `guardar()`
- línea 115: `cargar()`

**DocumentoService.java** — `src/main/java/pe/dracor/sgsao/service/DocumentoService.java`

- línea 108: `todos()`
- línea 114: `deRequerimiento()`
- línea 120: `dePropuesta()`
- línea 126: `deObra()`
- línea 132: `obtener()`
- línea 138: `subir()`
- línea 190: `anular()`
- línea 209: `recurso()`

**DocumentoRepository.java** — `src/main/java/pe/dracor/sgsao/repository/DocumentoRepository.java`

- línea 11: `findAllByOrderByFechaSubidaDesc()`
- línea 14: `findByRequerimientoIdOrderByFechaSubidaDesc()`
- línea 17: `findByPropuestaIdOrderByFechaSubidaDesc()`
- línea 20: `findByObraIdOrderByFechaSubidaDesc()`
- línea 23: `existsByPropuestaIdAndTipoIdAndAnuladoFalse()`

**TipoDocumentoRepository.java** — `src/main/java/pe/dracor/sgsao/repository/TipoDocumentoRepository.java`

- línea 12: `findAllByOrderByNombreAsc()`
- línea 15: `findByActivoTrueOrderByNombreAsc()`
- línea 18: `findByObligatorioTrueAndActivoTrue()`
- línea 21: `existsByNombreIgnoreCase()`
- línea 24: `existsByNombreIgnoreCaseAndIdNot()`
- línea 27: `findFirstByConformidadTrueAndActivoTrue()`

**Documento.java** — `src/main/java/pe/dracor/sgsao/domain/Documento.java`

- línea 13: declaración: public class Documento

**TipoDocumento.java** — `src/main/java/pe/dracor/sgsao/domain/TipoDocumento.java`

- línea 13: declaración: public class TipoDocumento

**lista.html** — `src/main/resources/templates/documentos/lista.html`

- línea 23: formulario → /documentos/{id}/anular

**detalle.html** — `src/main/resources/templates/obras/detalle.html`

- línea 163: sección: DOCUMENTOS DE LA OBRA (RF-07)
- línea 167: formulario → /documentos/subir

**detalle.html** — `src/main/resources/templates/propuestas/detalle.html`

- línea 56: sección: Documentos de la propuesta (RF-07); RN-08 exige los obligatorios
- línea 60: formulario → /documentos/subir

**detalle.html** — `src/main/resources/templates/requerimientos/detalle.html`

- línea 35: sección: Documentos del requerimiento, p. ej. los TDR (RF-07)
- línea 39: formulario → /documentos/subir

## Orden recomendado para localizar el código

1. Controlador: `DocumentoController.java`
2. Servicio: `AlmacenArchivos.java`, `DocumentoService.java`
3. Repositorio: `DocumentoRepository.java`, `TipoDocumentoRepository.java`
4. Entidad: `Documento.java`, `TipoDocumento.java`
5. Vista: `lista.html`, `detalle.html`, `detalle.html`, `detalle.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
