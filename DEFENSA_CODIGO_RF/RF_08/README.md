# RF-08 · Gestionar tipos documentales

## Funcionalidad

Mantener el catálogo de tipos de documentos y marcar los obligatorios y el de conformidad.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`DocumentoController.java`](CODIGO/web/DocumentoController.java) | `src/main/java/pe/dracor/sgsao/web/DocumentoController.java` |
| Servicio | [`DocumentoService.java`](CODIGO/service/DocumentoService.java) | `src/main/java/pe/dracor/sgsao/service/DocumentoService.java` |
| Repositorio | [`TipoDocumentoRepository.java`](CODIGO/repository/TipoDocumentoRepository.java) | `src/main/java/pe/dracor/sgsao/repository/TipoDocumentoRepository.java` |
| Entidad | [`TipoDocumento.java`](CODIGO/domain/TipoDocumento.java) | `src/main/java/pe/dracor/sgsao/domain/TipoDocumento.java` |
| Vista | [`tipo-form.html`](CODIGO/templates/documentos/tipo-form.html) | `src/main/resources/templates/documentos/tipo-form.html` |
| Vista | [`tipos.html`](CODIGO/templates/documentos/tipos.html) | `src/main/resources/templates/documentos/tipos.html` |
| Configuración | `DatosIniciales.java` (no copiado: contiene las claves de los usuarios de prueba) | `src/main/java/pe/dracor/sgsao/config/DatosIniciales.java` — `crearTiposDocumentales()` línea 115 |

## Métodos principales y líneas

**DocumentoController.java** — `src/main/java/pe/dracor/sgsao/web/DocumentoController.java`

- línea 88: `tipos()` — GET "/tipos-documento"
- línea 95: `nuevoTipo()` — GET "/tipos-documento/nuevo"
- línea 102: `editarTipo()` — GET "/tipos-documento/{id}/editar"
- línea 109: `guardarTipo()` — POST "/tipos-documento/guardar"
- línea 122: `estadoTipo()` — POST "/tipos-documento/{id}/estado"

**DocumentoService.java** — `src/main/java/pe/dracor/sgsao/service/DocumentoService.java`

- línea 51: `todosLosTipos()`
- línea 57: `tiposActivos()`
- línea 63: `obtenerTipo()`
- línea 69: `guardarTipo()`
- línea 96: `cambiarEstadoTipo()`
- línea 215: `obligatoriosFaltantes()`

**TipoDocumentoRepository.java** — `src/main/java/pe/dracor/sgsao/repository/TipoDocumentoRepository.java`

- línea 12: `findAllByOrderByNombreAsc()`
- línea 15: `findByActivoTrueOrderByNombreAsc()`
- línea 18: `findByObligatorioTrueAndActivoTrue()`
- línea 21: `existsByNombreIgnoreCase()`
- línea 24: `existsByNombreIgnoreCaseAndIdNot()`
- línea 27: `findFirstByConformidadTrueAndActivoTrue()`

**TipoDocumento.java** — `src/main/java/pe/dracor/sgsao/domain/TipoDocumento.java`

- línea 13: declaración: public class TipoDocumento

**tipo-form.html** — `src/main/resources/templates/documentos/tipo-form.html`

- línea 10: formulario → /tipos-documento/guardar

**tipos.html** — `src/main/resources/templates/documentos/tipos.html`

- línea 21: formulario → /tipos-documento/{id}/estado

## Orden recomendado para localizar el código

1. Controlador: `DocumentoController.java`
2. Servicio: `DocumentoService.java`
3. Repositorio: `TipoDocumentoRepository.java`
4. Entidad: `TipoDocumento.java`
5. Vista: `tipo-form.html`, `tipos.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
