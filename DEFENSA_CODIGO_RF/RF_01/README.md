# RF-01 · Iniciar y cerrar sesión

## Funcionalidad

Ingresar con usuario y contraseña, validando credenciales, estado y perfil; bloquear temporalmente la cuenta tras 5 intentos fallidos y cerrar la sesión.

## Archivos relacionados

| Capa | Archivo (copia en `CODIGO/`) | Ruta original |
|---|---|---|
| Controlador | [`LoginController.java`](CODIGO/web/LoginController.java) | `src/main/java/pe/dracor/sgsao/web/LoginController.java` |
| Servicio | [`IntentosLoginService.java`](CODIGO/service/IntentosLoginService.java) | `src/main/java/pe/dracor/sgsao/service/IntentosLoginService.java` |
| Servicio | [`UsuarioActual.java`](CODIGO/service/UsuarioActual.java) | `src/main/java/pe/dracor/sgsao/service/UsuarioActual.java` |
| Configuración | [`DracorUserDetailsService.java`](CODIGO/config/DracorUserDetailsService.java) | `src/main/java/pe/dracor/sgsao/config/DracorUserDetailsService.java` |
| Configuración | [`SecurityConfig.java`](CODIGO/config/SecurityConfig.java) | `src/main/java/pe/dracor/sgsao/config/SecurityConfig.java` |
| Repositorio | [`UsuarioRepository.java`](CODIGO/repository/UsuarioRepository.java) | `src/main/java/pe/dracor/sgsao/repository/UsuarioRepository.java` |
| Entidad | [`Rol.java`](CODIGO/domain/Rol.java) | `src/main/java/pe/dracor/sgsao/domain/Rol.java` |
| Entidad | [`Usuario.java`](CODIGO/domain/Usuario.java) | `src/main/java/pe/dracor/sgsao/domain/Usuario.java` |
| Vista | [`acceso-denegado.html`](CODIGO/templates/acceso-denegado.html) | `src/main/resources/templates/acceso-denegado.html` |
| Vista | [`layout.html`](CODIGO/templates/fragments/layout.html) | `src/main/resources/templates/fragments/layout.html` |
| Vista | [`login.html`](CODIGO/templates/login.html) | `src/main/resources/templates/login.html` |

## Métodos principales y líneas

**LoginController.java** — `src/main/java/pe/dracor/sgsao/web/LoginController.java`

- línea 15: `login()` — GET "/login"
- línea 21: `accesoDenegado()` — GET "/acceso-denegado"

**IntentosLoginService.java** — `src/main/java/pe/dracor/sgsao/service/IntentosLoginService.java`

- línea 28: `registrarFallo()`
- línea 48: `registrarExito()`

**UsuarioActual.java** — `src/main/java/pe/dracor/sgsao/service/UsuarioActual.java`

- línea 22: `get()`
- línea 33: `nombre()`

**DracorUserDetailsService.java** — `src/main/java/pe/dracor/sgsao/config/DracorUserDetailsService.java`

- línea 34: `loadUserByUsername()`

**SecurityConfig.java** — `src/main/java/pe/dracor/sgsao/config/SecurityConfig.java`

- línea 31: `passwordEncoder()`
- línea 37: `filterChain()`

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

**acceso-denegado.html** — `src/main/resources/templates/acceso-denegado.html`

- (sin métodos propios)

**layout.html** — `src/main/resources/templates/fragments/layout.html`

- línea 4: fragmento layout(titulo, menu, contenido)
- línea 47: formulario → /logout

**login.html** — `src/main/resources/templates/login.html`

- línea 30: sección: Spring Security procesa este formulario (RF-01)
- línea 31: formulario → /login

## Orden recomendado para localizar el código

1. Controlador: `LoginController.java`
2. Servicio: `IntentosLoginService.java`, `UsuarioActual.java`
3. Configuración: `DracorUserDetailsService.java`, `SecurityConfig.java`
4. Repositorio: `UsuarioRepository.java`
5. Entidad: `Rol.java`, `Usuario.java`
6. Vista: `acceso-denegado.html`, `layout.html`, `login.html`

---
Versión estudiada: commit `06b986b73752a5a28e3a00bc4223e51be0a351d7` (rama `main`).
