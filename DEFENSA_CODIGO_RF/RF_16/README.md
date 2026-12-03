# RF-16 · Consultar alertas

## Funcionalidad

Mostrar las actividades vencidas y las que vencen dentro de los días configurados.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`AlertaController.java`](CODIGO/web/AlertaController.java) | `src/main/java/pe/dracor/sgsao/web/AlertaController.java` |
| Servicio | [`AlertaService.java`](CODIGO/service/AlertaService.java) | `src/main/java/pe/dracor/sgsao/service/AlertaService.java` |
| Repositorio | [`ActividadRepository.java`](CODIGO/repository/ActividadRepository.java) | `src/main/java/pe/dracor/sgsao/repository/ActividadRepository.java` |
| Entidad | [`Actividad.java`](CODIGO/domain/Actividad.java) | `src/main/java/pe/dracor/sgsao/domain/Actividad.java` |
| Vista | [`alertas.html`](CODIGO/templates/alertas.html) | `src/main/resources/templates/alertas.html` |
| Vista | [`panel.html`](CODIGO/templates/panel.html) | `src/main/resources/templates/panel.html` |

## Métodos principales y líneas

**AlertaController.java** — `src/main/java/pe/dracor/sgsao/web/AlertaController.java`

- línea 24: `alertas()`

**AlertaService.java** — `src/main/java/pe/dracor/sgsao/service/AlertaService.java`

- línea 51: `vencidas()`
- línea 63: `porVencer()`

**ActividadRepository.java** — `src/main/java/pe/dracor/sgsao/repository/ActividadRepository.java`

- línea 24: `findVencidas()`
- línea 28: `findPorVencer()`

**Actividad.java** — `src/main/java/pe/dracor/sgsao/domain/Actividad.java`

- línea 13: declaración: public class Actividad

**alertas.html** — `src/main/resources/templates/alertas.html`

- (sin métodos propios)

**panel.html** — `src/main/resources/templates/panel.html`

- línea 41: sección: Alertas de actividades (RF-16)

## Orden recomendado para localizar el código

1. Controlador: `AlertaController.java`
2. Servicio: `AlertaService.java`
3. Repositorio: `ActividadRepository.java`
4. Entidad: `Actividad.java`
5. Vista: `alertas.html`, `panel.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
