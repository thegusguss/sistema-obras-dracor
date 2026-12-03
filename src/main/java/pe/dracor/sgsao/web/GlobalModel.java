package pe.dracor.sgsao.web;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import pe.dracor.sgsao.domain.Usuario;
import pe.dracor.sgsao.service.ReglaNegocioException;
import pe.dracor.sgsao.service.UsuarioActual;

/**
 * Datos comunes de todas las pantallas y manejo de errores.
 * Los errores inesperados se registran en el log con su detalle técnico, pero al usuario
 * solo se le muestra un mensaje general (no se exponen clases ni mensajes internos).
 */
@ControllerAdvice                              // aplica a todos los controladores
public class GlobalModel {

    // Logger para registrar errores en la consola o archivo de log
    private static final Logger LOG = LoggerFactory.getLogger(GlobalModel.class);

    // Usuario con sesion iniciada
    private final UsuarioActual actual;

    // Spring inyecta la dependencia por constructor
    public GlobalModel(UsuarioActual actual) {
        this.actual = actual;
    }

    // Agrega "yo" (usuario logueado) a todas las vistas: menu y permisos (RF-01)
    @ModelAttribute("yo")
    public Usuario yo() {
        return actual.get();
    }

    // Regla de negocio incumplida: error 400 con el mensaje de la regla
    @ExceptionHandler(ReglaNegocioException.class)
    public String reglaDeNegocio(ReglaNegocioException e, Model model, HttpServletResponse resp) {
        resp.setStatus(HttpStatus.BAD_REQUEST.value());
        return pagina(model, "No se pudo completar la operación", e.getMessage());
    }

    /** RNF-11: archivos de más de 10 MB. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String archivoGrande(MaxUploadSizeExceededException e, Model model, HttpServletResponse resp) {
        resp.setStatus(HttpStatus.PAYLOAD_TOO_LARGE.value());          // error 413
        return pagina(model, "Archivo demasiado grande", "El archivo supera el tamaño máximo permitido de 10 MB.");
    }

    // Faltan parametros o tienen formato incorrecto: error 400
    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public String datosInvalidos(Exception e, Model model, HttpServletResponse resp) {
        resp.setStatus(HttpStatus.BAD_REQUEST.value());
        LOG.debug("Solicitud con datos inválidos: {}", e.getMessage());   // solo en modo debug
        return pagina(model, "Datos incompletos o no válidos", "Revise los datos ingresados e inténtelo nuevamente.");
    }

    // Ruta inexistente: error 404
    @ExceptionHandler(NoResourceFoundException.class)
    public String noEncontrado(NoResourceFoundException e, Model model, HttpServletResponse resp) {
        resp.setStatus(HttpStatus.NOT_FOUND.value());
        return pagina(model, "Página no encontrada", "La página solicitada no existe o no está disponible.");
    }

    // Cualquier otro error: se registra el detalle y se muestra un mensaje generico (500)
    @ExceptionHandler(Exception.class)
    public String errorGeneral(Exception e, Model model, HttpServletResponse resp) {
        LOG.error("Error inesperado atendiendo la solicitud", e);
        resp.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        return pagina(model, "Ocurrió un error inesperado",
                "Intente nuevamente. Si el problema continúa, avise al administrador del sistema.");
    }

    // Arma la pagina de error con titulo y mensaje
    private String pagina(Model model, String titulo, String mensaje) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("mensaje", mensaje);
        model.addAttribute("yo", actual.get());            // para mostrar el menu
        return "error";                                    // templates/error.html
    }
}
