package domain.entities;

import domain.exceptions.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Clase que representa un proveedor de productos
 */
public class Proveedor {
    private Integer proveedoresId;
    private String nombre;
    private String contacto;
    private String telefono;
    private String direccion;
    private String email;
    private boolean activo;
    private List<Producto> productos;

    // Constructor vacío
    public Proveedor() {
        this.productos = new ArrayList<>();
        this.activo = true;
    }

    // Constructor completo
    public Proveedor(Integer proveedoresId, String nombre, String contacto, String telefono) 
            throws ValidationException {
        this();
        this.proveedoresId = proveedoresId;
        setNombre(nombre);
        setContacto(contacto);
        setTelefono(telefono);
    }

    // Getters y Setters con validaciones
    public Integer getProveedoresId() {
        return proveedoresId;
    }

    public void setProveedoresId(Integer proveedoresId) throws ValidationException {
        if (proveedoresId == null || proveedoresId <= 0) {
            throw new ValidationException("El ID del proveedor debe ser un número positivo");
        }
        this.proveedoresId = proveedoresId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidationException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidationException("El nombre del proveedor no puede estar vacío");
        }
        if (nombre.length() < 3) {
            throw new ValidationException("El nombre debe tener al menos 3 caracteres");
        }
        this.nombre = nombre.trim();
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) throws ValidationException {
        if (contacto == null || contacto.trim().isEmpty()) {
            throw new ValidationException("El nombre de contacto no puede estar vacío");
        }
        this.contacto = contacto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidationException {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new ValidationException("El teléfono no puede estar vacío");
        }
        // Validación básica de teléfono (solo números, espacios, guiones y paréntesis)
        if (!telefono.matches("[0-9\\s\\-()]+")) {
            throw new ValidationException("El formato del teléfono no es válido");
        }
        this.telefono = telefono.trim();
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion != null ? direccion.trim() : null;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws ValidationException {
        if (email != null && !email.trim().isEmpty()) {
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                throw new ValidationException("El formato del email no es válido");
            }
            this.email = email.trim().toLowerCase();
        } else {
            this.email = null;
        }
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public List<Producto> getProductos() {
        return new ArrayList<>(productos);
    }

    public void agregarProducto(Producto producto) throws ValidationException {
        if (producto == null) {
            throw new ValidationException("El producto no puede ser nulo");
        }
        if (!this.activo) {
            throw new ValidationException("No se pueden agregar productos a un proveedor inactivo");
        }
        this.productos.add(producto);
    }

    public void eliminarProducto(Producto producto) {
        this.productos.remove(producto);
    }

    public int getCantidadProductos() {
        return productos.size();
    }

    /**
     * Busca un producto por su ID
     */
    public Producto buscarProductoPorId(Integer productoId) {
        return productos.stream()
                .filter(p -> p.getProductosId().equals(productoId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Obtiene el valor total del inventario del proveedor
     */
    public double getValorInventarioTotal() {
        return productos.stream()
                .mapToDouble(p -> p.getPrecio())
                .sum();
    }

    /**
     * Activa el proveedor
     */
    public void activar() {
        this.activo = true;
    }

    /**
     * Desactiva el proveedor
     */
    public void desactivar() {
        this.activo = false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Proveedor proveedor = (Proveedor) o;
        return Objects.equals(proveedoresId, proveedor.proveedoresId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(proveedoresId);
    }

    @Override
    public String toString() {
        return "Proveedor{" +
                "proveedoresId=" + proveedoresId +
                ", nombre='" + nombre + '\'' +
                ", contacto='" + contacto + '\'' +
                ", telefono='" + telefono + '\'' +
                ", activo=" + activo +
                ", totalProductos=" + productos.size() +
                '}';
    }
}
