package repository;

import domain.entities.Usuario;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Repositorio para gestionar usuarios (Patrón Singleton)
 */
public class UsuarioRepository implements IRepository<Usuario, Integer> {
    
    private static UsuarioRepository instance;
    private final List<Usuario> usuarios;
    private Integer nextId;

    // Constructor privado (Singleton)
    private UsuarioRepository() {
        this.usuarios = new ArrayList<>();
        this.nextId = 1;
    }

    // Método para obtener la instancia única (Singleton)
    public static synchronized UsuarioRepository getInstance() {
        if (instance == null) {
            instance = new UsuarioRepository();
        }
        return instance;
    }

    @Override
    public Usuario save(Usuario usuario) throws ValidationException {
        if (usuario == null) {
            throw new ValidationException("El usuario no puede ser nulo");
        }
        
        // Verificar si el email ya existe
        if (existeEmail(usuario.getEmail(), null)) {
            throw new ValidationException("Ya existe un usuario con el email: " + usuario.getEmail());
        }
        
        // Asignar ID si no tiene
        if (usuario.getUsuariosId() == null) {
            usuario.setUsuariosId(nextId++);
        } else {
            // Actualizar nextId si el ID es mayor
            if (usuario.getUsuariosId() >= nextId) {
                nextId = usuario.getUsuariosId() + 1;
            }
        }
        
        usuarios.add(usuario);
        return usuario;
    }

    @Override
    public Optional<Usuario> findById(Integer id) {
        return usuarios.stream()
                .filter(u -> u.getUsuariosId().equals(id))
                .findFirst();
    }

    @Override
    public List<Usuario> findAll() {
        return new ArrayList<>(usuarios);
    }

    @Override
    public Usuario update(Usuario usuario) throws ValidationException, EntityNotFoundException {
        if (usuario == null) {
            throw new ValidationException("El usuario no puede ser nulo");
        }
        if (usuario.getUsuariosId() == null) {
            throw new ValidationException("El usuario debe tener un ID para ser actualizado");
        }
        
        // Buscar el usuario existente
        Usuario existente = findById(usuario.getUsuariosId())
                .orElseThrow(() -> new EntityNotFoundException("Usuario", usuario.getUsuariosId()));
        
        // Verificar si el email ya existe en otro usuario
        if (existeEmail(usuario.getEmail(), usuario.getUsuariosId())) {
            throw new ValidationException("Ya existe otro usuario con el email: " + usuario.getEmail());
        }
        
        // Actualizar campos
        existente.setNombre(usuario.getNombre());
        existente.setEmail(usuario.getEmail());
        existente.setDireccion(usuario.getDireccion());
        existente.setContrasena(usuario.getContrasena());
        
        return existente;
    }

    @Override
    public void deleteById(Integer id) throws EntityNotFoundException {
        Usuario usuario = findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuario", id));
        usuarios.remove(usuario);
    }

    @Override
    public boolean existsById(Integer id) {
        return usuarios.stream()
                .anyMatch(u -> u.getUsuariosId().equals(id));
    }

    @Override
    public long count() {
        return usuarios.size();
    }

    @Override
    public void deleteAll() {
        usuarios.clear();
        nextId = 1;
    }

    /**
     * Busca un usuario por email
     */
    public Optional<Usuario> findByEmail(String email) {
        return usuarios.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    /**
     * Busca usuarios por nombre (búsqueda parcial)
     */
    public List<Usuario> findByNombreContaining(String nombre) {
        return usuarios.stream()
                .filter(u -> u.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Verifica si existe un email (excluyendo un ID específico)
     */
    private boolean existeEmail(String email, Integer excludeId) {
        return usuarios.stream()
                .filter(u -> excludeId == null || !u.getUsuariosId().equals(excludeId))
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }

    /**
     * Autentica un usuario
     */
    public Optional<Usuario> autenticar(String email, String contrasena) {
        return usuarios.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email) && u.getContrasena().equals(contrasena))
                .findFirst();
    }

    /**
     * Obtiene usuarios con más de N pedidos
     */
    public List<Usuario> findUsuariosConMasDePedidos(int cantidadPedidos) {
        return usuarios.stream()
                .filter(u -> u.getCantidadPedidos() > cantidadPedidos)
                .collect(Collectors.toList());
    }
}
