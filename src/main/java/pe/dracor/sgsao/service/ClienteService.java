package pe.dracor.sgsao.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.dracor.sgsao.domain.Cliente;
import pe.dracor.sgsao.repository.ClienteRepository;

/** RF-03: clientes y entidades (RN-01 y RN-03). */
@Service
public class ClienteService {

    private final ClienteRepository repo;      // tabla de clientes
    private final HistorialService historial;  // auditoria de cambios

    // Spring inyecta las dependencias por constructor
    public ClienteService(ClienteRepository repo, HistorialService historial) {
        this.repo = repo;
        this.historial = historial;
    }

    // Lista todos los clientes o filtra por razon social / RUC (RF-03)
    @Transactional(readOnly = true)
    public List<Cliente> listar(String texto) {
        if (texto == null || texto.isBlank()) {
            return repo.findAllByOrderByRazonSocialAsc();      // sin filtro
        }
        String t = texto.trim();
        return repo.findByRazonSocialContainingIgnoreCaseOrRucContainingOrderByRazonSocialAsc(t, t);
    }

    // Clientes activos (para combos de requerimientos y obras) (RF-03)
    @Transactional(readOnly = true)
    public List<Cliente> activos() {
        return repo.findByActivoTrueOrderByRazonSocialAsc();
    }

    // Busca un cliente por id o lanza error si no existe (RF-03)
    @Transactional(readOnly = true)
    public Cliente obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new ReglaNegocioException("El cliente no existe."));
    }

    /** Crea o modifica un cliente validando RUC unico de 11 digitos (RN-01). (RF-03) */
    @Transactional
    public Cliente guardar(Cliente form) {
        boolean nuevo = form.getId() == null;                              // sin id = nuevo
        String ruc = form.getRuc() == null ? "" : form.getRuc().trim();

        // --- Validaciones ---
        if (form.getTipo() == null) {
            throw new ReglaNegocioException("Seleccione el tipo de cliente.");
        }
        if (form.getRazonSocial() == null || form.getRazonSocial().isBlank()) {
            throw new ReglaNegocioException("Ingrese la razón social o el nombre del cliente.");
        }
        if (!ruc.matches("\\d{11}")) {                                     // solo 11 numeros
            throw new ReglaNegocioException("El RUC debe tener exactamente 11 dígitos.");
        }
        // RUC repetido: al editar se excluye al propio cliente
        boolean duplicado = nuevo ? repo.existsByRuc(ruc) : repo.existsByRucAndIdNot(ruc, form.getId());
        if (duplicado) {
            throw new ReglaNegocioException("Ya existe un cliente registrado con el RUC " + ruc + ".");
        }

        // --- Copia los datos a la entidad ---
        Cliente c = nuevo ? new Cliente() : obtener(form.getId());
        c.setTipo(form.getTipo());
        c.setRazonSocial(form.getRazonSocial().trim());
        c.setRuc(ruc);
        c.setDireccion(limpiar(form.getDireccion()));          // opcionales: vacio = null
        c.setPersonaContacto(limpiar(form.getPersonaContacto()));
        c.setTelefono(limpiar(form.getTelefono()));
        c.setCorreo(limpiar(form.getCorreo()));
        if (nuevo) {
            c.setActivo(true);                                 // todo cliente nuevo inicia activo
        }
        c = repo.save(c);

        // Deja constancia en el historial
        historial.registrar("Cliente", c.getId(), null, nuevo ? "CREACION" : "MODIFICACION",
                (nuevo ? "Se registró el cliente " : "Se modificó el cliente ") + c.getRazonSocial() + " (RUC " + c.getRuc() + ")");
        return c;
    }

    // RN-03: los clientes no se eliminan, se activan o desactivan (RF-03)
    @Transactional
    public void cambiarEstado(Long id) {
        Cliente c = obtener(id);
        c.setActivo(!c.isActivo());                            // invierte el estado
        repo.save(c);
        historial.registrar("Cliente", c.getId(), null, "MODIFICACION",
                "El cliente " + c.getRazonSocial() + (c.isActivo() ? " fue activado." : " fue desactivado."));
    }

    // Convierte textos vacios en null y quita espacios sobrantes (RF-03)
    private String limpiar(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
