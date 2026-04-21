package service;

import domain.entities.Producto;
import domain.entities.Proveedor;
import domain.enums.CategoriaProducto;
import domain.exceptions.BusinessException;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.ValidationException;
import repository.ProductoRepository;
import repository.ProveedorRepository;

import java.util.List;

/**
 * Servicio para gestionar la lógica de negocio de productos
 */
public class ProductoService {
    
    private final ProductoRepository productoRepository;
    private final ProveedorRepository proveedorRepository;

    public ProductoService() {
        this.productoRepository = ProductoRepository.getInstance();
        this.proveedorRepository = ProveedorRepository.getInstance();
    }

    /**
     * Crea un nuevo producto
     */
    public Producto crearProducto(String nombre, Double precio, String descripcion, 
                                 Integer proveedorId, CategoriaProducto categoria) 
            throws ValidationException, EntityNotFoundException {
        // Verificar que el proveedor existe
        Proveedor proveedor = proveedorRepository.findById(proveedorId)
                .orElseThrow(() -> new EntityNotFoundException("Proveedor", proveedorId));
        
        Producto producto = new Producto(null, nombre, precio, descripcion, proveedorId, categoria);
        Producto productoGuardado = productoRepository.save(producto);
        
        // Agregar el producto al proveedor
        proveedor.agregarProducto(productoGuardado);
        
        return productoGuardado;
    }

    /**
     * Busca un producto por ID
     */
    public Producto buscarPorId(Integer id) throws EntityNotFoundException {
        return productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto", id));
    }

    /**
     * Obtiene todos los productos
     */
    public List<Producto> obtenerTodos() {
        return productoRepository.findAll();
    }

    /**
     * Obtiene productos disponibles
     */
    public List<Producto> obtenerDisponibles() {
        return productoRepository.findByDisponible(true);
    }

    /**
     * Actualiza un producto
     */
    public Producto actualizarProducto(Producto producto) throws ValidationException, EntityNotFoundException {
        return productoRepository.update(producto);
    }

    /**
     * Elimina un producto
     */
    public void eliminarProducto(Integer id) throws EntityNotFoundException {
        productoRepository.deleteById(id);
    }

    /**
     * Busca productos por categoría
     */
    public List<Producto> buscarPorCategoria(CategoriaProducto categoria) {
        return productoRepository.findByCategoria(categoria);
    }

    /**
     * Busca productos por nombre
     */
    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContaining(nombre);
    }

    /**
     * Busca productos por proveedor
     */
    public List<Producto> buscarPorProveedor(Integer proveedorId) throws EntityNotFoundException {
        // Verificar que el proveedor existe
        proveedorRepository.findById(proveedorId)
                .orElseThrow(() -> new EntityNotFoundException("Proveedor", proveedorId));
        
        return productoRepository.findByProveedorId(proveedorId);
    }

    /**
     * Busca productos disponibles por proveedor
     */
    public List<Producto> buscarDisponiblesPorProveedor(Integer proveedorId) 
            throws EntityNotFoundException {
        // Verificar que el proveedor existe
        proveedorRepository.findById(proveedorId)
                .orElseThrow(() -> new EntityNotFoundException("Proveedor", proveedorId));
        
        return productoRepository.findDisponiblesByProveedorId(proveedorId);
    }

    /**
     * Busca productos por rango de precio
     */
    public List<Producto> buscarPorRangoPrecio(Double min, Double max) throws ValidationException {
        if (min < 0 || max < 0) {
            throw new ValidationException("Los precios no pueden ser negativos");
        }
        if (min > max) {
            throw new ValidationException("El precio mínimo no puede ser mayor al máximo");
        }
        return productoRepository.findByPrecioBetween(min, max);
    }

    /**
     * Agrega stock a un producto
     */
    public void agregarStock(Integer productoId, int cantidad) 
            throws EntityNotFoundException, ValidationException {
        Producto producto = buscarPorId(productoId);
        producto.agregarStock(cantidad);
        productoRepository.update(producto);
    }

    /**
     * Reduce stock de un producto
     */
    public void reducirStock(Integer productoId, int cantidad) 
            throws EntityNotFoundException, ValidationException, BusinessException {
        Producto producto = buscarPorId(productoId);
        
        if (!producto.hayStock(cantidad)) {
            throw new BusinessException("No hay suficiente stock disponible del producto: " + producto.getNombre());
        }
        
        producto.reducirStock(cantidad);
        productoRepository.update(producto);
    }

    /**
     * Activa un producto
     */
    public void activarProducto(Integer productoId) throws EntityNotFoundException, ValidationException {
        Producto producto = buscarPorId(productoId);
        producto.activar();
        productoRepository.update(producto);
    }

    /**
     * Desactiva un producto
     */
    public void desactivarProducto(Integer productoId) throws EntityNotFoundException, ValidationException {
        Producto producto = buscarPorId(productoId);
        producto.desactivar();
        productoRepository.update(producto);
    }

    /**
     * Aplica descuento a un producto
     */
    public double calcularPrecioConDescuento(Integer productoId, double porcentaje) 
            throws EntityNotFoundException, ValidationException {
        Producto producto = buscarPorId(productoId);
        return producto.calcularPrecioConDescuento(porcentaje);
    }

    /**
     * Verifica disponibilidad de un producto
     */
    public boolean verificarDisponibilidad(Integer productoId, int cantidad) 
            throws EntityNotFoundException {
        Producto producto = buscarPorId(productoId);
        return producto.isDisponible() && producto.hayStock(cantidad);
    }

    /**
     * Obtiene el total de productos
     */
    public long contarProductos() {
        return productoRepository.count();
    }

    /**
     * Obtiene el total de productos disponibles
     */
    public long contarProductosDisponibles() {
        return productoRepository.findByDisponible(true).size();
    }
}
