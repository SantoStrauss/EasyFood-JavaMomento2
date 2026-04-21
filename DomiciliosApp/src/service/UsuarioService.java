package service;

import domain.entities.Direccion;
import domain.entities.Pedido;
import domain.entities.Usuario;
import domain.exceptions.BusinessException;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.ValidationException;
import repository.DireccionRepository;
import repository.UsuarioRepository;

import java.util.List;
import java.util.Optional;

/**
 * Servicio para gestionar la lógica de negocio de usuarios
 */
public class UsuarioService {
    
    private final UsuarioRepository usuarioRepository;
    private final DireccionRepository direccionRepository;

    public UsuarioService() {
        this.usuarioRepository = UsuarioRepository.getInstance();
        this.direccionRepository = DireccionRepository.getInstance();
    }

    /**
     * Registra un nuevo usuario
     */
    public Usuario registrarUsuario(String nombre, String email, String direccion, String contrasena) 
            throws ValidationException {
        Usuario usuario = new Usuario(null, nombre, email, direccion, contrasena);
        return usuarioRepository.save(usuario);
    }

    /**
     * Busca un usuario por ID
     */
    public Usuario buscarPorId(Integer id) throws EntityNotFoundException {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuario", id));
    }

    /**
     * Obtiene todos los usuarios
     */
    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    /**
     * Actualiza un usuario
     */
    public Usuario actualizarUsuario(Usuario usuario) throws ValidationException, EntityNotFoundException {
        return usuarioRepository.update(usuario);
    }

    /**
     * Elimina un usuario
     */
    public void eliminarUsuario(Integer id) throws EntityNotFoundException, BusinessException {
        Usuario usuario = buscarPorId(id);
        
        // Verificar si tiene pedidos activos
        if (usuario.getCantidadPedidos() > 0) {
            throw new BusinessException("No se puede eliminar un usuario con pedidos en el historial");
        }
        
        usuarioRepository.deleteById(id);
    }

    /**
     * Autentica un usuario
     */
    public Usuario autenticar(String email, String contrasena) throws BusinessException {
        Optional<Usuario> usuario = usuarioRepository.autenticar(email, contrasena);
        if (usuario.isEmpty()) {
            throw new BusinessException("Email o contraseña incorrectos");
        }
        return usuario.get();
    }

    /**
     * Busca un usuario por email
     */
    public Usuario buscarPorEmail(String email) throws EntityNotFoundException {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró un usuario con el email: " + email));
    }

    /**
     * Busca usuarios por nombre
     */
    public List<Usuario> buscarPorNombre(String nombre) {
        return usuarioRepository.findByNombreContaining(nombre);
    }

    /**
     * Agrega una dirección a un usuario
     */
    public void agregarDireccion(Integer usuarioId, Direccion direccion) 
            throws EntityNotFoundException, ValidationException {
        Usuario usuario = buscarPorId(usuarioId);
        
        // Establecer el ID del usuario en la dirección
        direccion.setIdUsuario(usuarioId);
        
        // Guardar la dirección en el repositorio
        direccionRepository.save(direccion);
        
        // Agregar la dirección al usuario
        usuario.agregarDireccion(direccion);
    }

    /**
     * Obtiene las direcciones de un usuario
     */
    public List<Direccion> obtenerDirecciones(Integer usuarioId) throws EntityNotFoundException {
        buscarPorId(usuarioId); // Verificar que el usuario existe
        return direccionRepository.findByUsuarioId(usuarioId);
    }

    /**
     * Agrega un pedido al historial del usuario
     */
    public void agregarPedidoAlHistorial(Integer usuarioId, Pedido pedido) 
            throws EntityNotFoundException, ValidationException {
        Usuario usuario = buscarPorId(usuarioId);
        usuario.agregarPedido(pedido);
    }

    /**
     * Obtiene el historial de pedidos de un usuario
     */
    public List<Pedido> obtenerHistorialPedidos(Integer usuarioId) throws EntityNotFoundException {
        Usuario usuario = buscarPorId(usuarioId);
        return usuario.getHistorialPedidos();
    }

    /**
     * Cambia la contraseña de un usuario
     */
    public void cambiarContrasena(Integer usuarioId, String contrasenaActual, String contrasenaNueva) 
            throws EntityNotFoundException, BusinessException, ValidationException {
        Usuario usuario = buscarPorId(usuarioId);
        
        if (!usuario.getContrasena().equals(contrasenaActual)) {
            throw new BusinessException("La contraseña actual es incorrecta");
        }
        
        usuario.setContrasena(contrasenaNueva);
        usuarioRepository.update(usuario);
    }

    /**
     * Obtiene estadísticas de un usuario
     */
    public String obtenerEstadisticas(Integer usuarioId) throws EntityNotFoundException {
        Usuario usuario = buscarPorId(usuarioId);
        StringBuilder stats = new StringBuilder();
        stats.append("=== Estadísticas del Usuario ===\n");
        stats.append("Nombre: ").append(usuario.getNombre()).append("\n");
        stats.append("Email: ").append(usuario.getEmail()).append("\n");
        stats.append("Total de pedidos: ").append(usuario.getCantidadPedidos()).append("\n");
        stats.append("Gasto total: $").append(String.format("%.2f", usuario.getGastoTotal())).append("\n");
        stats.append("Direcciones registradas: ").append(usuario.getDirecciones().size()).append("\n");
        return stats.toString();
    }

    /**
     * Obtiene el total de usuarios registrados
     */
    public long contarUsuarios() {
        return usuarioRepository.count();
    }
}
