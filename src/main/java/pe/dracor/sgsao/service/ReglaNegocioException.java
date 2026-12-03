package pe.dracor.sgsao.service;

/**
 * Error de validacion o de regla de negocio.
 * Los controladores la capturan y muestran su mensaje al usuario.
 */
public class ReglaNegocioException extends RuntimeException {

    // Crea la excepcion con el mensaje que vera el usuario
    public ReglaNegocioException(String mensaje) {
        super(mensaje);                                // guarda el mensaje en RuntimeException
    }
}
