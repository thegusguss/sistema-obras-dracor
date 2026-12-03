# RF-02 · Gestionar usuarios y perfiles

## Funcionalidad

Crear, editar y desactivar usuarios y asignarles uno o más perfiles.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`UsuarioController.java`](CODIGO/web/UsuarioController.java) | `src/main/java/pe/dracor/sgsao/web/UsuarioController.java` |
| Servicio | [`UsuarioService.java`](CODIGO/service/UsuarioService.java) | `src/main/java/pe/dracor/sgsao/service/UsuarioService.java` |
| Repositorio | [`UsuarioRepository.java`](CODIGO/repository/UsuarioRepository.java) | `src/main/java/pe/dracor/sgsao/repository/UsuarioRepository.java` |
| Entidad | [`Rol.java`](CODIGO/domain/Rol.java) | `src/main/java/pe/dracor/sgsao/domain/Rol.java` |
| Entidad | [`Usuario.java`](CODIGO/domain/Usuario.java) | `src/main/java/pe/dracor/sgsao/domain/Usuario.java` |
| Vista | [`form.html`](CODIGO/templates/usuarios/form.html) | `src/main/resources/templates/usuarios/form.html` |
| Vista | [`lista.html`](CODIGO/templates/usuarios/lista.html) | `src/main/resources/templates/usuarios/lista.html` |

## Métodos principales y líneas

**UsuarioController.java** — `src/main/java/pe/dracor/sgsao/web/UsuarioController.java`

- línea 33: `lista()`
- línea 40: `nuevo()` — GET "/nuevo"
- línea 48: `editar()` — GET "/{id}/editar"
- línea 54: `guardar()` — POST "/guardar"
- línea 68: `estado()` — POST "/{id}/estado"
- línea 79: `formulario()`

**UsuarioService.java** — `src/main/java/pe/dracor/sgsao/service/UsuarioService.java`

- línea 32: `listar()`
- línea 38: `activos()`
- línea 44: `obtener()`
- línea 50: `guardar()`
- línea 108: `cambiarEstado()`
- línea 126: `blank()`

**UsuarioRepository.java** — `src/main/java/pe/dracor/sgsao/repository/UsuarioRepository.java`

- línea 12: `findByUsername()`
- línea 15: `existsByUsername()`
- línea 18: `existsByUsernameAndIdNot()`
- línea 21: `findAllByOrderByApellidosAscNombresAsc()`
- línea 24: `findByActivoTrueOrderByApellidosAscNombresAsc()`

**Rol.java** — `src/main/java/pe/dracor/sgsao/domain/Rol.java`

- línea 7: declaración: public enum Rol

**Usuario.java** — `src/main/java/pe/dracor/sgsao/domain/Usuario.java`

- línea 150: `tieneRol()`

**form.html** — `src/main/resources/templates/usuarios/form.html`

- línea 10: formulario → /usuarios/guardar

**lista.html** — `src/main/resources/templates/usuarios/lista.html`

- línea 22: formulario → /usuarios/{id}/estado

## Orden recomendado para localizar el código

1. Controlador: `UsuarioController.java`
2. Servicio: `UsuarioService.java`
3. Repositorio: `UsuarioRepository.java`
4. Entidad: `Rol.java`, `Usuario.java`
5. Vista: `form.html`, `lista.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
