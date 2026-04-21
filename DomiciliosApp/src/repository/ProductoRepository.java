package repository;

import domain.entities.Producto;
import domain.enums.CategoriaProducto;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Repositorio para gestionar productos (Patrón Singleton)
 */
public class ProductoRepository implements IRepository<Producto, Integer> {
    
    private static ProductoRepository instance;
    private final List<Producto> productos;
    private Integer nextId;

    private ProductoRepository() {
        this.productos = new ArrayList<>();
        this.nextId = 1;
    }

    public static synchronized ProductoRepository getInstance() {
        if (instance == null) {
            instance = new ProductoRepository();
        }
        return instance;
    }

    @Override
    public Producto save(Producto producto) throws ValidationException {
        if (producto == null) {
            throw new ValidationException("El producto no puede ser nulo");
        }
        
        if (producto.getProductosId() == null) {
            producto.setProductosId(nextId++);
        } else {
            if (producto.getProductosId() >= nextId) {
                nextId = producto.getProductosId() + 1;
            }
        }
        
        productos.add(producto);
        return producto;
    }

    @Override
    public Optional<Producto> findById(Integer id) {
        return productos.stream()
                .filter(p -> p.getProductosId().equals(id))
                .findFirst();
    }

    @Override
    public List<Producto> findAll() {
        return new ArrayList<>(productos);
    }

    @Override
    public Producto update(Producto producto) throws ValidationException, EntityNotFoundException {
        if (producto == null) {
            throw new ValidationException("El producto no puede ser nulo");
        }
        if (producto.getProductosId() == null) {
            throw new ValidationException("El producto debe tener un ID para ser actualizado");
        }
        
        Producto existente = findById(producto.getProductosId())
                .orElseThrow(() -> new EntityNotFoundException("Producto", producto.getProductosId()));
        
        existente.setNombre(producto.getNombre());
        existente.setPrecio(producto.getPrecio());
        existente.setDescripcion(producto.getDescripcion());
        existente.setIdProveedor(producto.getIdProveedor());
        existente.setCategoria(producto.getCategoria());
        existente.setDisponible(producto.isDisponible());
        existente.setStock(producto.getStock());
        existente.setImagenUrl(producto.getImagenUrl());
        
        return existente;
    }

    @Override
    public void deleteById(Integer id) throws EntityNotFoundException {
        Producto producto = findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto", id));
        productos.remove(producto);
    }

    @Override
    public boolean existsById(Integer id) {
        return productos.stream()
                .anyMatch(p -> p.getProductosId().equals(id));
    }

    @Override
    public long count() {
        return productos.size();
    }

    @Override
    public void deleteAll() {
        productos.clear();
        nextId = 1;
    }

    /**
     * Busca productos por ID de proveedor
     */
    public List<Producto> findByProveedorId(Integer proveedorId) {
        return productos.stream()
                .filter(p -> p.getIdProveedor().equals(proveedorId))
                .collect(Collectors.toList());
    }

    /**
     * Busca productos por categoría
     */
    public List<Producto> findByCategoria(CategoriaProducto categoria) {
        return productos.stream()
                .filter(p -> p.getCategoria() == categoria)
                .collect(Collectors.toList());
    }

    /**
     * Busca productos disponibles
     */
    public List<Producto> findByDisponible(boolean disponible) {
        return productos.stream()
                .filter(p -> p.isDisponible() == disponible)
                .collect(Collectors.toList());
    }

    /**
     * Busca productos por nombre (búsqueda parcial)
     */
    public List<Producto> findByNombreContaining(String nombre) {
        return productos.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Busca productos por rango de precio
     */
    public List<Producto> findByPrecioBetween(Double precioMin, Double precioMax) {
        return productos.stream()
                .filter(p -> p.getPrecio() >= precioMin && p.getPrecio() <= precioMax)
                .collect(Collectors.toList());
    }

    /**
     * Busca productos con stock disponible
     */
    public List<Producto> findByStockGreaterThan(int stock) {
        return productos.stream()
                .filter(p -> p.getStock() > stock)
                .collect(Collectors.toList());
    }

    /**
     * Busca productos disponibles por proveedor
     */
    public List<Producto> findDisponiblesByProveedorId(Integer proveedorId) {
        return productos.stream()
                .filter(p -> p.getIdProveedor().equals(proveedorId) && p.isDisponible())
                .collect(Collectors.toList());
    }
}
