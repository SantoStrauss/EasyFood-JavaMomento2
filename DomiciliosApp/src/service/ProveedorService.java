package service;

import domain.entities.Producto;
import domain.entities.Proveedor;
import domain.exceptions.BusinessException;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.ValidationException;
import repository.ProveedorRepository;

import java.util.List;

/**
 * Servicio para gestionar la lógica de negocio de proveedores
 */
public class ProveedorService {
    
    private final ProveedorRepository proveedorRepository;

    public ProveedorService() {
        this.proveedorRepository = ProveedorRepository.getInstance();
    }

    /**
     * Registra un nuevo proveedor
     */
    public Proveedor registrarProveedor(String nombre, String contacto, String telefono, 
                                       String direccion, String email) 
            throws ValidationException {
        Proveedor proveedor = new Proveedor(null, nombre, contacto, telefono);
        proveedor.setDireccion(direccion);
        proveedor.setEmail(email);
        return proveedorRepository.save(proveedor);
    }

    /**
     * Busca un proveedor por ID
     */
    public Proveedor buscarPorId(Integer id) throws EntityNotFoundException {
        return proveedorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Proveedor", id));
    }

    /**
     * Obtiene todos los proveedores
     */
    public List<Proveedor> obtenerTodos() {
        return proveedorRepository.findAll();
    }

    /**
     * Obtiene proveedores activos
     */
    public List<Proveedor> obtenerActivos() {
        return proveedorRepository.findByActivo(true);
    }

    /**
     * Actualiza un proveedor
     */
    public Proveedor actualizarProveedor(Proveedor proveedor) 
            throws ValidationException, EntityNotFoundException {
        return proveedorRepository.update(proveedor);
    }

    /**
     * Elimina un proveedor
     */
    public void eliminarProveedor(Integer id) throws EntityNotFoundException, BusinessException {
        Proveedor proveedor = buscarPorId(id);
        
        // Verificar si tiene productos
        if (proveedor.getCantidadProductos() > 0) {
            throw new BusinessException("No se puede eliminar un proveedor con productos registrados");
        }
        
        proveedorRepository.deleteById(id);
    }

    /**
     * Busca proveedores por nombre
     */
    public List<Proveedor> buscarPorNombre(String nombre) {
        return proveedorRepository.findByNombreContaining(nombre);
    }

    /**
     * Busca un proveedor por email
     */
    public Proveedor buscarPorEmail(String email) throws EntityNotFoundException {
        return proveedorRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró un proveedor con el email: " + email));
    }

    /**
     * Activa un proveedor
     */
    public void activar(Integer proveedorId) throws EntityNotFoundException, ValidationException {
        Proveedor proveedor = buscarPorId(proveedorId);
        proveedor.activar();
        proveedorRepository.update(proveedor);
    }

    /**
     * Desactiva un proveedor
     */
    public void desactivar(Integer proveedorId) throws EntityNotFoundException, ValidationException {
        Proveedor proveedor = buscarPorId(proveedorId);
        proveedor.desactivar();
        proveedorRepository.update(proveedor);
    }

    /**
     * Agrega un producto a un proveedor
     */
    public void agregarProducto(Integer proveedorId, Producto producto) 
            throws EntityNotFoundException, ValidationException {
        Proveedor proveedor = buscarPorId(proveedorId);
        proveedor.agregarProducto(producto);
        proveedorRepository.update(proveedor);
    }

    /**
     * Obtiene los productos de un proveedor
     */
    public List<Producto> obtenerProductos(Integer proveedorId) throws EntityNotFoundException {
        Proveedor proveedor = buscarPorId(proveedorId);
        return proveedor.getProductos();
    }

    /**
     * Busca un producto específico de un proveedor
     */
    public Producto buscarProducto(Integer proveedorId, Integer productoId) 
            throws EntityNotFoundException {
        Proveedor proveedor = buscarPorId(proveedorId);
        Producto producto = proveedor.buscarProductoPorId(productoId);
        if (producto == null) {
            throw new EntityNotFoundException("El proveedor no tiene un producto con ID: " + productoId);
        }
        return producto;
    }

    /**
     * Obtiene estadísticas de un proveedor
     */
    public String obtenerEstadisticas(Integer proveedorId) throws EntityNotFoundException {
        Proveedor proveedor = buscarPorId(proveedorId);
        StringBuilder stats = new StringBuilder();
        stats.append("=== Estadísticas del Proveedor ===\n");
        stats.append("Nombre: ").append(proveedor.getNombre()).append("\n");
        stats.append("Contacto: ").append(proveedor.getContacto()).append("\n");
        stats.append("Teléfono: ").append(proveedor.getTelefono()).append("\n");
        stats.append("Email: ").append(proveedor.getEmail() != null ? proveedor.getEmail() : "N/A").append("\n");
        stats.append("Estado: ").append(proveedor.isActivo() ? "ACTIVO" : "INACTIVO").append("\n");
        stats.append("Total de productos: ").append(proveedor.getCantidadProductos()).append("\n");
        stats.append("Valor inventario: $").append(String.format("%.2f", proveedor.getValorInventarioTotal())).append("\n");
        return stats.toString();
    }

    /**
     * Obtiene el total de proveedores
     */
    public long contarProveedores() {
        return proveedorRepository.count();
    }

    /**
     * Obtiene el total de proveedores activos
     */
    public long contarProveedoresActivos() {
        return proveedorRepository.findByActivo(true).size();
    }
}
