package pe.dracor.sgsao.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import pe.dracor.sgsao.service.IntentosLoginService;

/**
 * Seguridad: autenticacion con formulario, contrasenas con BCrypt (RNF-03),
 * autorizacion por perfil (RN-05, RNF-04) y bloqueo temporal por intentos fallidos (RNF-05).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Nombres de los perfiles (sin el prefijo ROLE_)
    private static final String ADM = "ADMINISTRADOR";
    private static final String JEF = "JEFE_PROYECTO";
    private static final String SUP = "SUPERVISOR";
    private static final String ADT = "ADMINISTRATIVO";

    // Cifrado de contrasenas con BCrypt (nunca se guardan en texto plano) (RF-01)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Reglas de acceso por URL, login, logout y pagina de acceso denegado. (RF-01) */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, IntentosLoginService intentos) throws Exception {
        http
            // --- Autorizacion: que perfil puede entrar a cada ruta ---
            .authorizeHttpRequests(auth -> auth
                // Publico: login, estilos, imagenes y pagina de error
                .requestMatchers("/login", "/css/**", "/img/**", "/js/**", "/webjars/**", "/error").permitAll()
                // Solo administrador: usuarios y tipos documentales
                .requestMatchers("/usuarios/**", "/tipos-documento/**").hasRole(ADM)
                // Historial: administrador y jefe de proyecto
                .requestMatchers("/auditoria/**").hasAnyRole(ADM, JEF)
                // Modulo comercial
                .requestMatchers("/clientes/**", "/requerimientos/**", "/propuestas/**").hasAnyRole(ADM, ADT, JEF)
                // Crear, editar, cerrar obras y planificar actividades
                .requestMatchers("/obras/nueva", "/obras/guardar", "/obras/*/editar", "/obras/*/cerrar",
                        "/obras/*/estado", "/actividades/**").hasAnyRole(ADM, JEF)
                // Avances e incidencias (el supervisor trabaja en campo)
                .requestMatchers("/avances/**", "/incidencias/**").hasAnyRole(ADM, JEF, SUP)
                // CU-14: todos los perfiles adjuntan evidencias
                .requestMatchers("/evidencias/**").hasAnyRole(ADM, JEF, SUP, ADT)
                .requestMatchers("/documentos/**").hasAnyRole(ADM, ADT, JEF, SUP)
                // CU-19: el supervisor tambien consulta los reportes de obras; CU-20 no lo incluye
                .requestMatchers("/reportes").hasAnyRole(ADM, ADT, JEF, SUP)
                .requestMatchers("/reportes/obras", "/reportes/obras/**").hasAnyRole(ADM, JEF, SUP)
                .requestMatchers("/reportes/**").hasAnyRole(ADM, ADT, JEF)
                // Cualquier otra ruta: basta con haber iniciado sesion
                .anyRequest().authenticated())
            // --- Login con formulario propio ---
            .formLogin(form -> form
                .loginPage("/login")
                // Login correcto: reinicia intentos y va al panel
                .successHandler((request, response, authentication) -> {
                    intentos.registrarExito(authentication.getName());
                    response.sendRedirect(request.getContextPath() + "/");
                })
                // Login fallido: identifica el motivo para mostrar el mensaje adecuado
                .failureHandler((request, response, exception) -> {
                    String motivo = "credenciales";                    // usuario o clave incorrectos
                    if (exception instanceof DisabledException) {
                        motivo = "inactivo";                           // usuario desactivado
                    } else if (exception instanceof LockedException) {
                        motivo = "bloqueado";                          // ya estaba bloqueado
                    } else if (exception instanceof BadCredentialsException) {
                        // Suma un intento fallido; puede bloquear al usuario
                        boolean bloqueado = intentos.registrarFallo(request.getParameter("username"));
                        if (bloqueado) {
                            motivo = "bloqueado";
                        }
                    }
                    response.sendRedirect(request.getContextPath() + "/login?error=" + motivo);
                })
                .permitAll())
            // --- Cierre de sesion ---
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll())
            // Sin permiso: muestra la pagina de acceso denegado
            .exceptionHandling(ex -> ex.accessDeniedPage("/acceso-denegado"));
        return http.build();
    }
}
