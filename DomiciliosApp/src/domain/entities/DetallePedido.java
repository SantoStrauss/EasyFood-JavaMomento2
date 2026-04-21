package domain.entities;

import domain.exceptions.ValidationException;

import java.util.Objects;

/**
 * Clase que representa el detalle de un pedido
 */
public class DetallePedido {
    private Integer detalleId;
    private Integer pedidoId;
    private Integer productoId;
    private int cantidad;
    private Double precioUnitario;
    private Double subtotal;
    private String observaciones;
    
    // Referencia al producto (para facilitar el acceso)
    private Producto producto;

    // Constructor vacío
    public DetallePedido() {
    }

    // Constructor completo
    public DetallePedido(Integer detalleId, Integer pedidoId, Integer productoId, int cantidad, Double precioUnitario) 
            throws ValidationException {
        this.detalleId = detalleId;
        setPedidoId(pedidoId);
        setProductoId(productoId);
        setCantidad(cantidad);
        setPrecioUnitario(precioUnitario);
        calcularSubtotal();
    }

    // Constructor con producto
    public DetallePedido(Integer detalleId, Integer pedidoId, Producto producto, int cantidad) 
            throws ValidationException {
        this.detalleId = detalleId;
        setPedidoId(pedidoId);
        setProducto(producto);
        setCantidad(cantidad);
        if (producto != null) {
            setPrecioUnitario(producto.getPrecio());
        }
        calcularSubtotal();
    }

    // Getters y Setters con validaciones
    public Integer getDetalleId() {
        return detalleId;
    }

    public void setDetalleId(Integer detalleId) throws ValidationException {
        if (detalleId == null || detalleId <= 0) {
            throw new ValidationException("El ID del detalle debe ser un número positivo");
        }
        this.detalleId = detalleId;
    }

    public Integer getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(Integer pedidoId) throws ValidationException {
        if (pedidoId == null || pedidoId <= 0) {
            throw new ValidationException("El ID del pedido debe ser un número positivo");
        }
        this.pedidoId = pedidoId;
    }

    public Integer getProductoId() {
        return productoId;
    }

    public void setProductoId(Integer productoId) throws ValidationException {
        if (productoId == null || productoId <= 0) {
            throw new ValidationException("El ID del producto debe ser un número positivo");
        }
        this.productoId = productoId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) throws ValidationException {
        if (cantidad <= 0) {
            throw new ValidationException("La cantidad debe ser un número positivo");
        }
        if (cantidad > 100) {
            throw new ValidationException("La cantidad no puede superar las 100 unidades");
        }
        this.cantidad = cantidad;
        calcularSubtotal();
    }

    public Double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(Double precioUnitario) throws ValidationException {
        if (precioUnitario == null || precioUnitario <= 0) {
            throw new ValidationException("El precio unitario debe ser un número positivo");
        }
        this.precioUnitario = Math.round(precioUnitario * 100.0) / 100.0;
        calcularSubtotal();
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones != null ? observaciones.trim() : null;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) throws ValidationException {
        if (producto == null) {
            throw new ValidationException("El producto no puede ser nulo");
        }
        this.producto = producto;
        this.productoId = producto.getProductosId();
        this.precioUnitario = producto.getPrecio();
        calcularSubtotal();
    }

    /**
     * Calcula el subtotal del detalle
     */
    private void calcularSubtotal() {
        if (this.cantidad > 0 && this.precioUnitario != null && this.precioUnitario > 0) {
            this.subtotal = Math.round(this.cantidad * this.precioUnitario * 100.0) / 100.0;
        } else {
            this.subtotal = 0.0;
        }
    }

    /**
     * Recalcula el subtotal (útil si se modifica cantidad o precio)
     */
    public void recalcularSubtotal() {
        calcularSubtotal();
    }

    /**
     * Incrementa la cantidad del detalle
     */
    public void incrementarCantidad(int cantidad) throws ValidationException {
        if (cantidad <= 0) {
            throw new ValidationException("La cantidad a incrementar debe ser positiva");
        }
        setCantidad(this.cantidad + cantidad);
    }

    /**
     * Decrementa la cantidad del detalle
     */
    public void decrementarCantidad(int cantidad) throws ValidationException {
        if (cantidad <= 0) {
            throw new ValidationException("La cantidad a decrementar debe ser positiva");
        }
        int nuevaCantidad = this.cantidad - cantidad;
        if (nuevaCantidad <= 0) {
            throw new ValidationException("La cantidad resultante debe ser mayor a cero");
        }
        setCantidad(nuevaCantidad);
    }

    /**
     * Aplica un descuento al precio unitario
     */
    public void aplicarDescuento(double porcentaje) throws ValidationException {
        if (porcentaje < 0 || porcentaje > 100) {
            throw new ValidationException("El porcentaje de descuento debe estar entre 0 y 100");
        }
        double descuento = this.precioUnitario * (porcentaje / 100);
        setPrecioUnitario(this.precioUnitario - descuento);
    }

    /**
     * Obtiene el nombre del producto
     */
    public String getNombreProducto() {
        return producto != null ? producto.getNombre() : "Producto ID: " + productoId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DetallePedido that = (DetallePedido) o;
        return Objects.equals(detalleId, that.detalleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(detalleId);
    }

    @Override
    public String toString() {
        return "DetallePedido{" +
                "detalleId=" + detalleId +
                ", producto='" + getNombreProducto() + '\'' +
                ", cantidad=" + cantidad +
                ", precioUnitario=" + precioUnitario +
                ", subtotal=" + subtotal +
                '}';
    }
}
