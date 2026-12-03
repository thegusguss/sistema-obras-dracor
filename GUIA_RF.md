# Guía de los 20 requerimientos funcionales en el código

## Cómo ubicar cualquier RF en 3 pasos

1. **Buscar la etiqueta:** en NetBeans, `Ctrl+Shift+F` → escribir `RF-11` → Buscar. Salen todas las clases de ese RF.
   (Para abrir una clase por nombre: `Alt+Shift+O` y escribir, por ejemplo, `AvanceService`.)
2. **Ir siempre primero al Service:** ahí están las reglas de negocio (validaciones, cálculos, errores).
3. **Seguir las capas** si preguntan "¿y cómo llega a la base de datos?":

```
Pantalla (templates/*.html)
   ↓  el usuario envía el formulario
web/XxxController      → recibe la URL (/obras, /avances...) y llama al servicio
   ↓
service/XxxService     → REGLAS DE NEGOCIO (aquí se explica casi todo)
   ↓
repository/XxxRepository → consultas a MySQL (Spring Data JPA)
   ↓
domain/Xxx             → la entidad = una tabla de la base de datos
```

Truco para recordar el nombre: el RF de **obras** está en `ObraController` + `ObraService` + `Obra`;
el de **incidencias** en `IncidenciaController` + `IncidenciaService` + `Incidencia`, y así con todos.

Todas las rutas Java empiezan en `src/main/java/pe/dracor/sgsao/`. Las líneas indicadas son de esta copia comentada.

---

## Módulo 1 · Acceso y usuarios

### RF-01 · Iniciar y cerrar sesión
**Qué hace:** entra con usuario y contraseña; verifica que el usuario esté activo y no bloqueado; tras 5 intentos fallidos bloquea la cuenta un tiempo; permite cerrar sesión.
**Dónde mirar:**
- `config/SecurityConfig.java` — `filterChain` (línea 37): qué pantallas ve cada perfil, login, logout, bloqueo.
- `service/IntentosLoginService.java` — `registrarFallo` (28) cuenta los intentos; `registrarExito` (48) los reinicia.
- `config/DracorUserDetailsService.java` — `loadUserByUsername` (34): busca el usuario y revisa si está bloqueado (43).
- `web/LoginController.java` + `templates/login.html`.
**Reglas:** RN-04 (contraseña cifrada con BCrypt), RN-05 (perfiles), RN-06 (inactivo/bloqueado no entra).

### RF-02 · Gestionar usuarios y perfiles
**Qué hace:** crear, editar y desactivar usuarios; asignar uno o varios perfiles (Administrador, Jefe de proyecto, Supervisor, Administrativo).
**Dónde mirar:** `service/UsuarioService.java` — `guardar` (50) y `cambiarEstado` (108). Ruta `/usuarios`.
**Reglas:** RN-02 (DNI 8 dígitos), RN-03 (usuario único), RN-04 (clave mínimo 8), RN-05 (un admin no se quita su propio perfil).

---

## Módulo 2 · Clientes y propuestas

### RF-03 · Gestionar clientes o entidades
**Qué hace:** registrar, editar y buscar clientes con su RUC y datos de contacto.
**Dónde mirar:** `service/ClienteService.java` — `listar` (24, búsqueda) y `guardar` (46). Ruta `/clientes`.
**Reglas:** RN-01 (RUC de 11 dígitos), RN-03 (RUC único).

### RF-04 · Registrar requerimientos
**Qué hace:** registrar lo que pide un cliente: descripción, origen (correo, carta, SEACE...), fecha de recepción y fecha límite. Los TDR se adjuntan como documento.
**Dónde mirar:** `service/RequerimientoService.java` — `guardar` (42). Entidad `domain/Requerimiento.java`. Ruta `/requerimientos`.

### RF-05 · Gestionar propuestas y cotizaciones
**Qué hace:** registrar la propuesta con monto y fecha de envío, y moverla de estado: en preparación → pendiente de respuesta → observada / aceptada / rechazada.
**Dónde mirar:** `service/PropuestaService.java` — `guardar` (97) y `cambiarEstado` (129); `siguientesEstados` (91) dice a qué estados puede pasar. Ruta `/propuestas`.
**Reglas:** RN-08 (no pasa a "pendiente de respuesta" si le falta un documento obligatorio).

### RF-06 · Registrar respuestas y observaciones
**Qué hace:** guardar lo que respondió el cliente sobre una propuesta (respuesta u observación, con fecha). Una observación deja la propuesta como "observada".
**Dónde mirar:** `service/PropuestaService.java` — `registrarRespuesta` (156). Entidad `domain/RespuestaPropuesta.java`. Se usa desde el detalle de la propuesta (`/propuestas/{id}/respuesta`).

---

## Módulo 3 · Documentos

### RF-07 · Gestionar documentos
**Qué hace:** subir, clasificar por tipo, consultar, descargar y anular documentos de un requerimiento, propuesta u obra. **No se borran: se anulan con motivo.**
**Dónde mirar:** `service/DocumentoService.java` — `subir` (138) y `anular` (190). El archivo físico lo guarda `service/AlmacenArchivos.java` (valida tipo y tamaño). Ruta `/documentos`.
**Reglas:** RN-17 (se anula una sola vez, con motivo), RN-20 (a una obra cerrada no se le adjuntan ni anulan documentos).

### RF-08 · Gestionar tipos documentales
**Qué hace:** catálogo de tipos (contrato, plano, acta...). Se marca cuáles son **obligatorios** (para enviar propuestas) y cuál es de **conformidad** (para cerrar obras).
**Dónde mirar:** `service/DocumentoService.java` — `guardarTipo` (69) y `cambiarEstadoTipo` (96). Los tipos iniciales se crean en `config/DatosIniciales.java` (102).
**Reglas:** RN-03 (nombre único).

---

## Módulo 4 · Obras y avance (el núcleo del sistema)

### RF-09 · Registrar obras o servicios
**Qué hace:** registrar la obra a partir de una propuesta aceptada **o** de una orden de servicio/contrato, con código, fechas previstas y estado.
**Dónde mirar:** `service/ObraService.java` — `guardar` (156) y `cambiarEstado` (246). Ruta `/obras`.
**Reglas:** RN-03 (código único), RN-07 (una propuesta aceptada solo origina una obra), RN-09 (fechas).

### RF-10 · Planificar actividades y responsables
**Qué hace:** crear las actividades de la obra con responsable, fechas y **peso**; reasignar responsable y justificar una actividad.
**Dónde mirar:** `service/ActividadService.java` — `guardar` (49), `reasignar` (115), `justificar` (137). Ruta `/actividades`.
**Reglas:** RN-09 (las fechas de la actividad deben estar dentro del plazo de la obra).

### RF-11 · Registrar avance de actividades
**Qué hace:** registrar el % de avance (0 a 100) con fecha y observación. Si el avance **baja**, exige el motivo.
**Dónde mirar:** `service/AvanceService.java` — `registrar` (44). Validaciones en orden: obra activa → supervisor solo sus actividades → fecha → porcentaje → motivo si baja (76). Luego guarda y recalcula la obra. Ruta `/avances`.
**Reglas:** RN-10 (0–100, no antes del inicio, motivo si baja), RN-14 (estado: Pendiente / En proceso / Terminada, en `domain/Actividad.java` línea 155).

### RF-12 · Calcular el avance de la obra
**Qué hace:** el avance de la obra es el **promedio ponderado** por el peso de sus actividades; con eso se actualiza el estado de la obra.
**Dónde mirar:** `service/ObraService.java` — `promedio` (113) hace el cálculo; `recalcularEstado` (334) cambia el estado (planificada / en ejecución / finalizada). El campo `peso` está en `domain/Actividad.java` (41).
**Ejemplo para explicar:** actividad A 100 % con peso 3, actividad B 0 % con peso 1 → (100×3 + 0×1) / 4 = **75 %**.
**Reglas:** RN-11 (promedio ponderado, 1 decimal), RN-15 (estado de la obra).

### RF-13 · Registrar incidencias
**Qué hace:** registrar problemas en la obra (tipo, descripción, responsable) y marcarlos como resueltos con su solución.
**Dónde mirar:** `service/IncidenciaService.java` — `registrar` (49) y `resolver` (85). Se usa desde el detalle de la obra.
**Reglas:** RN-18.

### RF-14 · Adjuntar evidencias
**Qué hace:** subir fotos o archivos a una obra, actividad o incidencia. Se anulan, no se eliminan.
**Dónde mirar:** `service/EvidenciaService.java` — `subir` (63) y `anular` (108).
**Reglas:** RN-17.

---

## Módulo 5 · Control y seguimiento

### RF-15 · Consultar historial de actualizaciones
**Qué hace:** muestra quién cambió qué y cuándo (avances, cambios de estado, modificaciones).
**Dónde mirar:** `service/HistorialService.java` — `registrar` (28). **Todos los servicios lo llaman** al final de cada cambio (busca `historial.registrar` y verás que aparece en todo el sistema). Pantalla: `web/AuditoriaController.java`, ruta `/auditoria`.
**Reglas:** RN-19.

### RF-16 · Alertar actividades vencidas o por vencer
**Qué hace:** lista las actividades vencidas (fecha fin pasada y sin terminar) y las que vencen en los próximos días (3 por defecto, configurable).
**Dónde mirar:** las consultas están en `repository/ActividadRepository.java` (líneas 22 y 26); `service/AlertaService.java` — `vencidas` (51) y `porVencer` (63). Ruta `/alertas`.
**Reglas:** RN-12 (vencida), RN-13 (por vencer).

### RF-17 · Registrar cierre y conformidad
**Qué hace:** cerrar formalmente la obra con fecha de término. Solo se puede si todas las actividades están terminadas o justificadas **y** hay un acta de conformidad. Luego la obra queda en solo lectura.
**Dónde mirar:** `service/ObraService.java` — `pendientesDeCierre` (271) dice qué falta; `cerrar` (301) cierra. La conformidad se verifica en `DocumentoService.tieneConformidad` (228).
**Reglas:** RN-16 (condiciones de cierre), RN-20 (obra cerrada = solo lectura).

### RF-18 · Consultar el panel de obras
**Qué hace:** página de inicio con indicadores: obras por estado, avance promedio, retrasos, incidencias y alertas.
**Dónde mirar:** `service/DashboardService.java` — `resumen` (35). Pantalla `templates/panel.html`, controlador `web/PanelController.java`.

---

## Módulo 6 · Reportes

### RF-19 · Generar reportes de obras
**Qué hace:** reporte de obras (pendientes, en ejecución, retrasadas, finalizadas) exportable a **PDF** o **Excel**.
**Dónde mirar:** `service/ReporteService.java` — `obras` (49). La exportación la hacen `util/ExportadorPdf.java` (OpenPDF) y `util/ExportadorExcel.java` (Apache POI). Ruta `/reportes/obras`.

### RF-20 · Generar reportes de propuestas y documentos
**Qué hace:** reporte de propuestas por estado (con total de montos) y de documentos por obra o propuesta, en PDF o Excel.
**Dónde mirar:** `service/ReporteService.java` — `propuestas` (97) y `documentos` (117). Mismos exportadores que RF-19.

---

## Resumen rápido (para tener a la vista en la expo)

| RF | Abrir este archivo | Método clave |
|---|---|---|
| 01 | `config/SecurityConfig` | `filterChain` |
| 02 | `service/UsuarioService` | `guardar` |
| 03 | `service/ClienteService` | `guardar` |
| 04 | `service/RequerimientoService` | `guardar` |
| 05 | `service/PropuestaService` | `guardar`, `cambiarEstado` |
| 06 | `service/PropuestaService` | `registrarRespuesta` |
| 07 | `service/DocumentoService` | `subir`, `anular` |
| 08 | `service/DocumentoService` | `guardarTipo` |
| 09 | `service/ObraService` | `guardar` |
| 10 | `service/ActividadService` | `guardar`, `reasignar` |
| 11 | `service/AvanceService` | `registrar` |
| 12 | `service/ObraService` | `promedio` |
| 13 | `service/IncidenciaService` | `registrar`, `resolver` |
| 14 | `service/EvidenciaService` | `subir`, `anular` |
| 15 | `service/HistorialService` | `registrar` |
| 16 | `service/AlertaService` | `vencidas`, `porVencer` |
| 17 | `service/ObraService` | `cerrar` |
| 18 | `service/DashboardService` | `resumen` |
| 19 | `service/ReporteService` | `obras` |
| 20 | `service/ReporteService` | `propuestas`, `documentos` |

**Si te preguntan algo general:**
- *¿Dónde se valida?* → en el Service; si algo no cumple, lanza `ReglaNegocioException` con el mensaje que ve el usuario.
- *¿Cómo se guarda?* → el Service llama al Repository (`repo.save(...)`), que lo guarda en MySQL.
- *¿Quién puede entrar a cada pantalla?* → `config/SecurityConfig.java`, según el perfil.
- *¿Cómo se registra la auditoría?* → `historial.registrar(...)` al final de cada método que cambia datos.
