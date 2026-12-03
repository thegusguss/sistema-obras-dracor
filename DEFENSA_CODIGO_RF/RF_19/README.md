# RF-19 · Generar reportes de obras

## Funcionalidad

Generar reportes de obras pendientes, en ejecución, retrasadas y finalizadas, exportables a PDF o Excel.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`ReporteController.java`](CODIGO/web/ReporteController.java) | `src/main/java/pe/dracor/sgsao/web/ReporteController.java` |
| Servicio | [`ObraService.java`](CODIGO/service/ObraService.java) | `src/main/java/pe/dracor/sgsao/service/ObraService.java` |
| Servicio | [`ReporteService.java`](CODIGO/service/ReporteService.java) | `src/main/java/pe/dracor/sgsao/service/ReporteService.java` |
| Utilidad | [`ExportadorExcel.java`](CODIGO/util/ExportadorExcel.java) | `src/main/java/pe/dracor/sgsao/util/ExportadorExcel.java` |
| Utilidad | [`ExportadorPdf.java`](CODIGO/util/ExportadorPdf.java) | `src/main/java/pe/dracor/sgsao/util/ExportadorPdf.java` |
| Utilidad | [`ReporteTabla.java`](CODIGO/util/ReporteTabla.java) | `src/main/java/pe/dracor/sgsao/util/ReporteTabla.java` |
| Vista | [`_tabla.html`](CODIGO/templates/reportes/_tabla.html) | `src/main/resources/templates/reportes/_tabla.html` |
| Vista | [`indice.html`](CODIGO/templates/reportes/indice.html) | `src/main/resources/templates/reportes/indice.html` |
| Vista | [`obras.html`](CODIGO/templates/reportes/obras.html) | `src/main/resources/templates/reportes/obras.html` |

## Métodos principales y líneas

**ReporteController.java** — `src/main/java/pe/dracor/sgsao/web/ReporteController.java`

- línea 43: `indice()`
- línea 51: `obras()` — GET "/obras"
- línea 60: `obrasPdf()` — GET "/obras/pdf"
- línea 66: `obrasExcel()` — GET "/obras/excel"
- línea 124: `pdf()`
- línea 129: `excel()`
- línea 134: `descarga()`

**ObraService.java** — `src/main/java/pe/dracor/sgsao/service/ObraService.java`

- línea 67: `obtener()`
- línea 73: `todas()`
- línea 79: `resumenes()`
- línea 90: `resumen()`
- línea 95: `resumen()`
- línea 113: `promedio()`
- línea 129: `calcularAvance()`
- línea 135: `sugerirCodigo()`
- línea 148: `siguientesEstados()`
- línea 156: `guardar()`
- línea 246: `cambiarEstado()`
- línea 271: `pendientesDeCierre()`
- línea 281: `pendientesDeActividades()`
- línea 301: `cerrar()`
- línea 334: `recalcularEstado()`

**ReporteService.java** — `src/main/java/pe/dracor/sgsao/service/ReporteService.java`

- línea 49: `obras()`
- línea 141: `resumirTexto()`

**ExportadorExcel.java** — `src/main/java/pe/dracor/sgsao/util/ExportadorExcel.java`

- línea 25: `generar()`

**ExportadorPdf.java** — `src/main/java/pe/dracor/sgsao/util/ExportadorPdf.java`

- línea 28: `generar()`

**ReporteTabla.java** — `src/main/java/pe/dracor/sgsao/util/ReporteTabla.java`

- línea 22: `agregar()`

**_tabla.html** — `src/main/resources/templates/reportes/_tabla.html`

- línea 4: fragmento tabla(t)

**indice.html** — `src/main/resources/templates/reportes/indice.html`

- (sin métodos propios)

**obras.html** — `src/main/resources/templates/reportes/obras.html`

- línea 14: formulario → /reportes/obras

## Orden recomendado para localizar el código

1. Controlador: `ReporteController.java`
2. Servicio: `ObraService.java`, `ReporteService.java`
3. Utilidad: `ExportadorExcel.java`, `ExportadorPdf.java`, `ReporteTabla.java`
4. Vista: `_tabla.html`, `indice.html`, `obras.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
