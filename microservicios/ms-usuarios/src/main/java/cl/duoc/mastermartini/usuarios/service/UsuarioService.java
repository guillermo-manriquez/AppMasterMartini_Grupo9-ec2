package cl.duoc.mastermartini.usuarios.service;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import cl.duoc.mastermartini.usuarios.dto.CambioRolRequest;
import cl.duoc.mastermartini.usuarios.dto.LoginRequest;
import cl.duoc.mastermartini.usuarios.dto.UsuarioRequest;
import cl.duoc.mastermartini.usuarios.dto.UsuarioResponse;
import cl.duoc.mastermartini.usuarios.exception.AccesoDenegadoException;
import cl.duoc.mastermartini.usuarios.exception.ConflictoException;
import cl.duoc.mastermartini.usuarios.exception.CredencialesInvalidasException;
import cl.duoc.mastermartini.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.mastermartini.usuarios.exception.ValidacionException;
import cl.duoc.mastermartini.usuarios.model.Rol;
import cl.duoc.mastermartini.usuarios.model.Usuario;
import cl.duoc.mastermartini.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

/**
 * Lógica de negocio de los usuarios (clientes y prospectos).
 */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioResponse> listar() {
        return repo.findAll().stream().map(UsuarioResponse::desde).toList();
    }

    // Segmentación: usuarios de un tipo de negocio (sin importar mayúsculas)
    public List<UsuarioResponse> listarPorTipoNegocio(String tipoNegocio) {
        return repo.findByTipoNegocioIgnoreCase(tipoNegocio.trim()).stream().map(UsuarioResponse::desde).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscar(id));
    }

    public UsuarioResponse crear(UsuarioRequest req) {
        // Al crear, la clave es obligatoria (el largo mínimo ya lo valida @Pattern en el DTO)
        if (estaVacio(req.getClave())) {
            throw new ValidacionException("clave", "La clave es obligatoria");
        }

        String correo = req.getCorreo().trim();
        if (repo.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("El correo " + correo + " ya está registrado");
        }

        String handle;
        if (estaVacio(req.getHandle())) {
            handle = generarHandle(req.getNombre());
        } else {
            handle = normalizarHandle(req.getHandle());
            if (repo.existsByHandleIgnoreCase(handle)) {
                throw new ConflictoException("El handle " + handle + " ya está en uso");
            }
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(req.getNombre().trim());
        usuario.setTelefono(req.getTelefono());
        usuario.setRut(req.getRut());
        usuario.setTipoNegocio(req.getTipoNegocio());
        usuario.setTamanoNegocio(req.getTamanoNegocio());
        usuario.setIntereses(req.getIntereses());
        usuario.setCorreo(correo);
        usuario.setHandle(handle);
        usuario.setClave(passwordEncoder.encode(req.getClave()));
        usuario.setFechaRegistro(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        // El registro es público: siempre crea CLIENTE (el DTO no tiene campo rol, así que
        // un "rol" enviado en el JSON se ignora). Solo un ADMIN cambia roles con cambiarRol().
        usuario.setRol(Rol.CLIENTE);
        return UsuarioResponse.desde(repo.save(usuario));
    }

    public UsuarioResponse actualizar(Long id, UsuarioRequest req) {
        Usuario usuario = buscar(id);

        String correo = req.getCorreo().trim();
        if (repo.existsByCorreoIgnoreCaseAndIdNot(correo, id)) {
            throw new ConflictoException("El correo " + correo + " ya está registrado");
        }

        // Si el handle viene vacío se mantiene el actual
        if (!estaVacio(req.getHandle())) {
            String handle = normalizarHandle(req.getHandle());
            if (repo.existsByHandleIgnoreCaseAndIdNot(handle, id)) {
                throw new ConflictoException("El handle " + handle + " ya está en uso");
            }
            usuario.setHandle(handle);
        }

        usuario.setNombre(req.getNombre().trim());
        usuario.setCorreo(correo);

        // Campos opcionales: si vienen null se mantiene el valor actual
        // (así la app puede enviar solo lo que el usuario editó)
        if (req.getTelefono() != null) usuario.setTelefono(req.getTelefono());
        if (req.getRut() != null) usuario.setRut(req.getRut());
        if (req.getTipoNegocio() != null) usuario.setTipoNegocio(req.getTipoNegocio());
        if (req.getTamanoNegocio() != null) usuario.setTamanoNegocio(req.getTamanoNegocio());
        if (req.getIntereses() != null) usuario.setIntereses(req.getIntereses());

        // Si la clave viene vacía o null se mantiene la anterior
        if (!estaVacio(req.getClave())) {
            usuario.setClave(passwordEncoder.encode(req.getClave()));
        }
        return UsuarioResponse.desde(repo.save(usuario));
    }

    public void eliminar(Long id) {
        Usuario usuario = buscar(id); // lanza 404 si no existe
        repo.delete(usuario);
    }

    // Login: compara la clave escrita con el hash BCrypt guardado
    public UsuarioResponse login(LoginRequest req) {
        Usuario usuario = repo.findByCorreoIgnoreCase(req.getCorreo().trim())
                .orElseThrow(CredencialesInvalidasException::new);
        if (!passwordEncoder.matches(req.getClave(), usuario.getClave())) {
            throw new CredencialesInvalidasException();
        }
        return UsuarioResponse.desde(usuario);
    }

    // Cambia el rol de un usuario. Solo lo puede hacer un ADMIN (solicitanteId = cabecera X-Usuario-Id).
    // 403 si el solicitante no existe o no es ADMIN; 404 si el usuario a cambiar no existe;
    // 409 si un ADMIN intenta cambiar su propio rol (así nunca se queda el sistema sin administrador por error).
    public UsuarioResponse cambiarRol(Long id, Long solicitanteId, CambioRolRequest req) {
        boolean esAdmin = repo.findById(solicitanteId)
                .map(u -> u.getRol() == Rol.ADMIN)
                .orElse(false);
        if (!esAdmin) {
            throw new AccesoDenegadoException("Solo un administrador puede cambiar roles");
        }

        Usuario usuario = buscar(id);
        if (id.equals(solicitanteId)) {
            throw new ConflictoException("Un administrador no puede cambiar su propio rol");
        }

        usuario.setRol(req.getRol());
        return UsuarioResponse.desde(repo.save(usuario));
    }

    private Usuario buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario con id " + id + " no encontrado"));
    }

    // Asegura que el handle empiece con "@" (ej: "chefana" -> "@chefana")
    private String normalizarHandle(String handle) {
        String limpio = handle.trim();
        return limpio.startsWith("@") ? limpio : "@" + limpio;
    }

    // Genera un handle desde el nombre: "Ana Pérez" -> "@anaperez" (y "@anaperez2" si ya existe)
    private String generarHandle(String nombre) {
        String base = Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")          // quita tildes
                .toLowerCase()
                .replaceAll("[^a-z0-9]", "");      // deja solo letras y números
        if (base.isEmpty()) {
            base = "usuario";
        }
        if (base.length() > 50) {
            base = base.substring(0, 50);
        }
        String handle = "@" + base;
        int numero = 2;
        while (repo.existsByHandleIgnoreCase(handle)) {
            handle = "@" + base + numero;
            numero++;
        }
        return handle;
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
