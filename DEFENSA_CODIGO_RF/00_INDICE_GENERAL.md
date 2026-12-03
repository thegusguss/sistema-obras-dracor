# Defensa de código SGSAO-DRACOR · Índice general

## Versión estudiada

- Repositorio: `thegusguss/sistema-obras-dracor`
- Rama: `main`
- Commit: `06b986b73752a5a28e3a00bc4223e51be0a351d7`
- Mensaje: Ready 2
- Fecha del commit: 2026-12-03 11:35:11 -0500
- Estado de Git al generar (fuera de esta carpeta): (limpio: sin cambios sin confirmar)
- Fuentes usadas: `MAPA_RF.md`, `GUIA_RF.md` y el código de `src/` de ese commit.
- Los archivos de `CODIGO/` son copias exactas (verificadas byte a byte con SHA-256).

## Requerimientos

| RF | Nombre | Controladores | Servicios / config / util | Repositorios | Entidades | Vistas |
|---|---|---|---|---|---|---|
| [RF-01](RF_01/README.md) | Iniciar y cerrar sesión | LoginController | IntentosLoginService<br>UsuarioActual<br>DracorUserDetailsService<br>SecurityConfig | UsuarioRepository | Rol<br>Usuario | acceso-denegado.html<br>fragments/layout.html<br>login.html |
| [RF-02](RF_02/README.md) | Gestionar usuarios y perfiles | UsuarioController | UsuarioService | UsuarioRepository | Rol<br>Usuario | usuarios/form.html<br>usuarios/lista.html |
| [RF-03](RF_03/README.md) | Gestionar clientes | ClienteController | ClienteService | ClienteRepository | Cliente<br>TipoCliente | clientes/form.html<br>clientes/lista.html |
| [RF-04](RF_04/README.md) | Registrar requerimientos | RequerimientoController | RequerimientoService | ClienteRepository<br>RequerimientoRepository | Cliente<br>OrigenRequerimiento<br>Requerimiento | requerimientos/detalle.html<br>requerimientos/form.html<br>requerimientos/lista.html |
| [RF-05](RF_05/README.md) | Gestionar propuestas | PropuestaController | DocumentoService<br>PropuestaService | PropuestaRepository<br>RequerimientoRepository | EstadoPropuesta<br>Propuesta<br>Requerimiento | propuestas/detalle.html<br>propuestas/form.html<br>propuestas/lista.html |
| [RF-06](RF_06/README.md) | Registrar respuestas y observaciones | PropuestaController | PropuestaService | PropuestaRepository<br>RespuestaPropuestaRepository | EstadoPropuesta<br>Propuesta<br>RespuestaPropuesta<br>TipoRespuesta | propuestas/detalle.html |
| [RF-07](RF_07/README.md) | Gestionar documentos | DocumentoController | AlmacenArchivos<br>DocumentoService | DocumentoRepository<br>TipoDocumentoRepository | Documento<br>TipoDocumento | documentos/lista.html<br>obras/detalle.html<br>propuestas/detalle.html<br>requerimientos/detalle.html |
| [RF-08](RF_08/README.md) | Gestionar tipos documentales | DocumentoController | DocumentoService | TipoDocumentoRepository | TipoDocumento | documentos/tipo-form.html<br>documentos/tipos.html |
| [RF-09](RF_09/README.md) | Registrar obras | ObraController | ObraService | ClienteRepository<br>ObraRepository<br>PropuestaRepository | EstadoObra<br>Obra<br>OrigenObra | obras/detalle.html<br>obras/form.html<br>obras/lista.html |
| [RF-10](RF_10/README.md) | Planificar actividades y responsables | ActividadController | ActividadService | ActividadRepository<br>ObraRepository<br>UsuarioRepository | Actividad | actividades/form.html<br>obras/detalle.html |
| [RF-11](RF_11/README.md) | Registrar avance de actividades | AvanceController | AvanceService | ActividadRepository<br>AvanceActividadRepository | Actividad<br>AvanceActividad | avances/form.html<br>fragments/ui.html<br>obras/detalle.html |
| [RF-12](RF_12/README.md) | Calcular avance de obra | ObraController | ObraResumen<br>ObraService | ActividadRepository<br>ObraRepository | Actividad<br>EstadoObra<br>Obra | fragments/ui.html<br>obras/detalle.html<br>obras/lista.html |
| [RF-13](RF_13/README.md) | Registrar incidencias | IncidenciaController | IncidenciaService | IncidenciaRepository | EstadoIncidencia<br>Incidencia<br>TipoIncidencia | obras/detalle.html |
| [RF-14](RF_14/README.md) | Adjuntar evidencias | EvidenciaController | AlmacenArchivos<br>EvidenciaService | EvidenciaRepository | Evidencia | obras/detalle.html |
| [RF-15](RF_15/README.md) | Consultar historial | AuditoriaController | HistorialService | HistorialActualizacionRepository | HistorialActualizacion | auditoria.html<br>obras/detalle.html |
| [RF-16](RF_16/README.md) | Consultar alertas | AlertaController | AlertaService | ActividadRepository | Actividad | alertas.html<br>panel.html |
| [RF-17](RF_17/README.md) | Registrar cierre y conformidad | ObraController | DocumentoService<br>ObraService | DocumentoRepository<br>ObraRepository | EstadoObra<br>Obra | obras/detalle.html |
| [RF-18](RF_18/README.md) | Consultar panel de obras | PanelController | AlertaService<br>DashboardService<br>ObraResumen<br>ObraService<br>PanelResumen | IncidenciaRepository<br>PropuestaRepository | — | fragments/ui.html<br>panel.html |
| [RF-19](RF_19/README.md) | Generar reportes de obras | ReporteController | ObraService<br>ReporteService<br>ExportadorExcel<br>ExportadorPdf<br>ReporteTabla | — | — | reportes/_tabla.html<br>reportes/indice.html<br>reportes/obras.html |
| [RF-20](RF_20/README.md) | Generar reportes de propuestas y documentos | ReporteController | PropuestaService<br>ReporteService<br>ExportadorExcel<br>ExportadorPdf<br>ReporteTabla | DocumentoRepository | — | reportes/_tabla.html<br>reportes/documentos.html<br>reportes/indice.html<br>reportes/propuestas.html |
