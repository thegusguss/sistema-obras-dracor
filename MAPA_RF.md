# Mapa de requerimientos funcionales → código

Rutas relativas a `src/main/java/pe/dracor/sgsao/`. Cada clase tiene arriba un comentario `/** RF-XX: ... */`
y dentro, comentarios por bloque y por línea. Para encontrar un RF en NetBeans: **Ctrl+Shift+F** y buscar `RF-11`, por ejemplo.

Cada RF sigue el mismo recorrido de capas:
**vista (templates) → web/Controller → service/Service (reglas de negocio) → repository/Repository → domain/Entidad (tabla)**

| RF | Funcionalidad | Controlador | Servicio (reglas) | Entidad / repositorio |
|---|---|---|---|---|
| RF-01 | Iniciar sesión, bloqueo tras 5 intentos | `web/LoginController` | `config/SecurityConfig`, `config/DracorUserDetailsService`, `service/IntentosLoginService` | `domain/Usuario` |
| RF-02 | Usuarios y perfiles | `web/UsuarioController` | `service/UsuarioService` | `domain/Usuario`, `domain/Rol` |
| RF-03 | Clientes y entidades | `web/ClienteController` | `service/ClienteService` | `domain/Cliente`, `domain/TipoCliente` |
| RF-04 | Requerimientos de clientes | `web/RequerimientoController` | `service/RequerimientoService` | `domain/Requerimiento`, `domain/OrigenRequerimiento` |
| RF-05 | Propuestas y cotizaciones | `web/PropuestaController` | `service/PropuestaService` (`guardar`, `cambiarEstado`) | `domain/Propuesta`, `domain/EstadoPropuesta` |
| RF-06 | Respuestas y observaciones del cliente | `web/PropuestaController` (`/respuesta`) | `service/PropuestaService.registrarRespuesta` | `domain/RespuestaPropuesta`, `domain/TipoRespuesta` |
| RF-07 | Documentos (subir, descargar, anular) | `web/DocumentoController` | `service/DocumentoService`, `service/AlmacenArchivos` | `domain/Documento` |
| RF-08 | Tipos documentales | `web/DocumentoController` (`/tipos-documento`) | `service/DocumentoService` (`guardarTipo`) | `domain/TipoDocumento` |
| RF-09 | Registrar obras | `web/ObraController` | `service/ObraService.guardar` | `domain/Obra`, `domain/OrigenObra`, `domain/EstadoObra` |
| RF-10 | Actividades y responsables | `web/ActividadController` | `service/ActividadService` | `domain/Actividad` |
| RF-11 | Registrar avance de actividades | `web/AvanceController` | `service/AvanceService.registrar` | `domain/AvanceActividad` |
| RF-12 | Avance de obra (promedio ponderado) | `web/ObraController` (detalle) | `service/ObraService.promedio` | `domain/Actividad` (campo `peso`) |
| RF-13 | Incidencias | `web/IncidenciaController` | `service/IncidenciaService` | `domain/Incidencia`, `domain/TipoIncidencia` |
| RF-14 | Evidencias | `web/EvidenciaController` | `service/EvidenciaService` | `domain/Evidencia` |
| RF-15 | Historial de actualizaciones | `web/AuditoriaController` | `service/HistorialService` | `domain/HistorialActualizacion` |
| RF-16 | Alertas de vencidas y por vencer | `web/AlertaController` | `service/AlertaService` | `repository/ActividadRepository` (`findVencidas`, `findPorVencer`) |
| RF-17 | Cierre formal con conformidad | `web/ObraController` (`/cerrar`) | `service/ObraService.cerrar`, `pendientesDeCierre` | `repository/DocumentoRepository` |
| RF-18 | Panel de obras | `web/PanelController` | `service/DashboardService` | `service/PanelResumen`, `service/ObraResumen` |
| RF-19 | Reporte de obras (PDF / Excel) | `web/ReporteController` (`/obras`) | `service/ReporteService.obras` | `util/ExportadorPdf`, `util/ExportadorExcel` |
| RF-20 | Reportes de propuestas y documentos | `web/ReporteController` | `service/ReporteService.propuestas`, `documentos` | `util/ExportadorPdf`, `util/ExportadorExcel` |

## Archivos comunes (no son de un RF concreto)
- `SgsaoDracorApplication` — clase principal, arranca el sistema.
- `config/DatosIniciales` — usuarios de prueba, tipos documentales y datos demo.
- `web/GlobalModel` — usuario logueado en todas las vistas y manejo de errores.
- `service/UsuarioActual`, `service/ReglaNegocioException`, `util/Redireccion`, `util/ReporteTabla`.
- `service/RespaldoService` — respaldo diario (RNF-08).
