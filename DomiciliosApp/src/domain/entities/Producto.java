package domain.entities;

import domain.enums.CategoriaProducto;
import domain.exceptions.ValidationException;

import java.util.Objects;

/**
 * Clase que representa un producto
 */
public class Producto {
    private Integer productosId;
    private String nombre;
    private Double precio;
    private String descripcion;
    private Integer idProveedor;
    private CategoriaProducto categoria;
    private boolean disponible;
    private int stock;
    private String imagenUrl;

    // Constructor vacío
    public Producto() {
        this.disponible = true;
        this.stock = 0;
    }

    // Constructor completo
    public Producto(Integer productosId, String nombre, Double precio, String descripcion, Integer idProveedor) 
            throws ValidationException {
        this();
        this.productosId = productosId;
        setNombre(nombre);
        setPrecio(precio);
        setDescripcion(descripcion);
        setIdProveedor(idProveedor);
    }

    // Constructor con categoría
    public Producto(Integer productosId, String nombre, Double precio, String descripcion, 
                   Integer idProveedor, CategoriaProducto categoria) throws ValidationException {
        this(productosId, nombre, precio, descripcion, idProveedor);
        this.categoria = categoria;
    }

    // Getters y Setters con validaciones
    public Integer getProductosId() {
        return productosId;
    }

    public void setProductosId(Integer productosId) throws ValidationException {
        if (productosId == null || productosId <= 0) {
            throw new ValidationException("El ID del producto debe ser un número positivo");
        }
        this.productosId = productosId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidationException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidationException("El nombre del producto no puede estar vacío");
        }
        if (nombre.length() < 3) {
            throw new ValidationException("El nombre debe tener al menos 3 caracteres");
        }
        this.nombre = nombre.trim();
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) throws ValidationException {
        if (precio == null || precio <= 0) {
            throw new ValidationException("El precio debe ser un número positivo");
        }
        if (precio > 1000000) {
            throw new ValidationException("El precio no puede superar $1,000,000");
        }
        this.precio = Math.round(precio * 100.0) / 100.0; // Redondear a 2 decimales
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws ValidationException {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new ValidationException("La descripción del producto no puede estar vacía");
        }
        this.descripcion = descripcion.trim();
    }

    public Integer getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(Integer idProveedor) throws ValidationException {
        if (idProveedor == null || idProveedor <= 0) {
            throw new ValidationException("El ID del proveedor debe ser un número positivo");
        }
        this.idProveedor = idProveedor;
    }

    public CategoriaProducto getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaProducto categoria) {
        this.categoria = categoria;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) throws ValidationException {
        if (stock < 0) {
            throw new ValidationException("El stock no puede ser negativo");
        }
        this.stock = stock;
        // Si el stock es 0, marcar como no disponible
        if (stock == 0) {
            this.disponible = false;
        }
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    /**
     * Incrementa el stock del producto
     */
    public void agregarStock(int cantidad) throws ValidationException {
        if (cantidad <= 0) {
            throw new ValidationException("La cantidad a agregar debe ser positiva");
        }
        this.stock += cantidad;
        if (this.stock > 0) {
            this.disponible = true;
        }
    }

    /**
     * Decrementa el stock del producto
     */
    public void reducirStock(int cantidad) throws ValidationException {
        if (cantidad <= 0) {
            throw new ValidationException("La cantidad a reducir debe ser positiva");
        }
        if (cantidad > this.stock) {
            throw new ValidationException("No hay suficiente stock disponible");
        }
        this.stock -= cantidad;
        if (this.stock == 0) {
            this.disponible = false;
        }
    }

    /**
     * Verifica si hay suficiente stock
     */
    public boolean hayStock(int cantidad) {
        return this.stock >= cantidad;
    }

    /**
     * Calcula el precio con descuento
     */
    public double calcularPrecioConDescuento(double porcentajeDescuento) throws ValidationException {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new ValidationException("El porcentaje de descuento debe estar entre 0 y 100");
        }
        double descuento = precio * (porcentajeDescuento / 100);
        return Math.round((precio - descuento) * 100.0) / 100.0;
    }

    /**
     * Activa el producto
     */
    public void activar() {
        this.disponible = true;
    }

    /**
     * Desactiva el producto
     */
    public void desactivar() {
        this.disponible = false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Producto producto = (Producto) o;
        return Objects.equals(productosId, producto.productosId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productosId);
    }

    @Override
    public String toString() {
        return "Producto{" +
                "productosId=" + productosId +
                ", nombre='" + nombre + '\'' +
                ", precio=" + precio +
                ", categoria=" + (categoria != null ? categoria.name() : "SIN_CATEGORIA") +
                ", disponible=" + disponible +
                ", stock=" + stock +
                '}';
    }
}
