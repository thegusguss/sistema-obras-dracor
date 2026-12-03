package pe.dracor.sgsao.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Seguridad (comun a todos los RF): las redirecciones solo llevan a rutas internas del sistema. */
class RedireccionTest {

    // Seguridad: acepta redirecciones internas
    @Test
    void aceptaRutasInternas() {
        assertEquals("redirect:/obras/3", Redireccion.seguro("/obras/3", "/documentos"));
    }

    // Seguridad: rechaza redirecciones a otros sitios
    @Test
    void rechazaSitiosExternos() {
        assertEquals("redirect:/documentos", Redireccion.seguro("https://otro.com", "/documentos"));
        assertEquals("redirect:/documentos", Redireccion.seguro("//otro.com", "/documentos"));
        assertEquals("redirect:/documentos", Redireccion.seguro("/\\otro.com", "/documentos"));
        assertEquals("redirect:/documentos", Redireccion.seguro(null, "/documentos"));
    }
}
