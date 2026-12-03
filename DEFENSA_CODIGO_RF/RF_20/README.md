# RF-20 · Generar reportes de propuestas y documentos

## Funcionalidad

Generar reportes de propuestas por estado y de documentos por obra o propuesta, exportables a PDF o Excel.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`ReporteController.java`](CODIGO/web/ReporteController.java) | `src/main/java/pe/dracor/sgsao/web/ReporteController.java` |
| Servicio | [`PropuestaService.java`](CODIGO/service/PropuestaService.java) | `src/main/java/pe/dracor/sgsao/service/PropuestaService.java` |
| Servicio | [`ReporteService.java`](CODIGO/service/ReporteService.java) | `src/main/java/pe/dracor/sgsao/service/ReporteService.java` |
| Repositorio | [`DocumentoRepository.java`](CODIGO/repository/DocumentoRepository.java) | `src/main/java/pe/dracor/sgsao/repository/DocumentoRepository.java` |
| Utilidad | [`ExportadorExcel.java`](CODIGO/util/ExportadorExcel.java) | `src/main/java/pe/dracor/sgsao/util/ExportadorExcel.java` |
| Utilidad | [`ExportadorPdf.java`](CODIGO/util/ExportadorPdf.java) | `src/main/java/pe/dracor/sgsao/util/ExportadorPdf.java` |
| Utilidad | [`ReporteTabla.java`](CODIGO/util/ReporteTabla.java) | `src/main/java/pe/dracor/sgsao/util/ReporteTabla.java` |
| Vista | [`_tabla.html`](CODIGO/templates/reportes/_tabla.html) | `src/main/resources/templates/reportes/_tabla.html` |
| Vista | [`documentos.html`](CODIGO/templates/reportes/documentos.html) | `src/main/resources/templates/reportes/documentos.html` |
| Vista | [`indice.html`](CODIGO/templates/reportes/indice.html) | `src/main/resources/templates/reportes/indice.html` |
| Vista | [`propuestas.html`](CODIGO/templates/reportes/propuestas.html) | `src/main/resources/templates/reportes/propuestas.html` |

## Métodos principales y líneas

**ReporteController.java** — `src/main/java/pe/dracor/sgsao/web/ReporteController.java`

- línea 43: `indice()`
- línea 74: `propuestas()` — GET "/propuestas"
- línea 83: `propuestasPdf()` — GET "/propuestas/pdf"
- línea 89: `propuestasExcel()` — GET "/propuestas/excel"
- línea 97: `documentos()` — GET "/documentos"
- línea 109: `documentosPdf()` — GET "/documentos/pdf"
- línea 116: `documentosExcel()` — GET "/documentos/excel"
- línea 124: `pdf()`
- línea 129: `excel()`
- línea 134: `descarga()`

**PropuestaService.java** — `src/main/java/pe/dracor/sgsao/service/PropuestaService.java`

- línea 61: `listar()`
- línea 67: `porRequerimiento()`
- línea 73: `aceptadas()`
- línea 79: `obtener()`
- línea 85: `respuestasDe()`
- línea 91: `siguientesEstados()`
- línea 97: `guardar()`
- línea 129: `cambiarEstado()`
- línea 156: `registrarRespuesta()`

**ReporteService.java** — `src/main/java/pe/dracor/sgsao/service/ReporteService.java`

- línea 97: `propuestas()`
- línea 117: `documentos()`
- línea 141: `resumirTexto()`

**DocumentoRepository.java** — `src/main/java/pe/dracor/sgsao/repository/DocumentoRepository.java`

- línea 11: `findAllByOrderByFechaSubidaDesc()`
- línea 14: `findByRequerimientoIdOrderByFechaSubidaDesc()`
- línea 17: `findByPropuestaIdOrderByFechaSubidaDesc()`
- línea 20: `findByObraIdOrderByFechaSubidaDesc()`
- línea 23: `existsByPropuestaIdAndTipoIdAndAnuladoFalse()`

**ExportadorExcel.java** — `src/main/java/pe/dracor/sgsao/util/ExportadorExcel.java`

- línea 25: `generar()`

**ExportadorPdf.java** — `src/main/java/pe/dracor/sgsao/util/ExportadorPdf.java`

- línea 28: `generar()`

**ReporteTabla.java** — `src/main/java/pe/dracor/sgsao/util/ReporteTabla.java`

- línea 22: `agregar()`

**_tabla.html** — `src/main/resources/templates/reportes/_tabla.html`

- línea 4: fragmento tabla(t)

**documentos.html** — `src/main/resources/templates/reportes/documentos.html`

- línea 14: formulario → /reportes/documentos

**indice.html** — `src/main/resources/templates/reportes/indice.html`

- (sin métodos propios)

**propuestas.html** — `src/main/resources/templates/reportes/propuestas.html`

- línea 14: formulario → /reportes/propuestas

## Orden recomendado para localizar el código

1. Controlador: `ReporteController.java`
2. Servicio: `PropuestaService.java`, `ReporteService.java`
3. Repositorio: `DocumentoRepository.java`
4. Utilidad: `ExportadorExcel.java`, `ExportadorPdf.java`, `ReporteTabla.java`
5. Vista: `_tabla.html`, `documentos.html`, `indice.html`, `propuestas.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
