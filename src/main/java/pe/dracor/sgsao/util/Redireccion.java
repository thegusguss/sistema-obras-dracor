package pe.dracor.sgsao.util;

/** Evita redirecciones a sitios externos: solo se aceptan rutas internas. */
public final class Redireccion {

    // Clase de utilidades: no se instancia
    private Redireccion() {
    }

    /**
     * Devuelve "redirect:volver" si la ruta es interna y segura;
     * en otro caso redirige a la ruta por defecto.
     */
    public static String seguro(String volver, String porDefecto) {
        // "/\otro.com" lo interpretan los navegadores como "//otro.com", por eso se rechazan las barras invertidas
        if (volver != null && volver.startsWith("/") && !volver.startsWith("//") && !volver.contains("://")
                && !volver.contains("\\") && volver.chars().noneMatch(Character::isISOControl)) {
            return "redirect:" + volver;               // ruta interna valida
        }
        return "redirect:" + porDefecto;               // ruta sospechosa: se ignora
    }
}
