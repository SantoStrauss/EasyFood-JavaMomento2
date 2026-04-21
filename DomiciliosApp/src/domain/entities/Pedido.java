package domain.entities;

import domain.enums.EstadoPedido;
import domain.exceptions.ValidationException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Clase que representa un pedido
 */
public class Pedido {
    private Integer idPedidos;
    private Integer idUsuarios;
    private Integer idProveedor;
    private Integer idDireccion;
    private Integer repartidorId;
    private LocalDateTime fechaPedido;
    private Double total;
    private EstadoPedido estado;
    private String observaciones;
    private Double costoEnvio;
    private Double propina;
    private List<DetallePedido> detalles;
    
    // Referencias para facilitar el acceso
    private Usuario usuario;
    private Repartidor repartidor;
    private Direccion direccionEntrega;
    private Proveedor proveedor;

    // Constructor vacío
    public Pedido() {
        this.detalles = new ArrayList<>();
        this.fechaPedido = LocalDateTime.now();
        this.estado = EstadoPedido.PENDIENTE;
        this.total = 0.0;
        this.costoEnvio = 0.0;
        this.propina = 0.0;
    }

    // Constructor completo
    public Pedido(Integer idPedidos, Integer idUsuarios, Integer idProveedor, Integer idDireccion) 
            throws ValidationException {
        this();
        this.idPedidos = idPedidos;
        setIdUsuarios(idUsuarios);
        setIdProveedor(idProveedor);
        setIdDireccion(idDireccion);
    }

    // Getters y Setters con validaciones
    public Integer getIdPedidos() {
        return idPedidos;
    }

    public void setIdPedidos(Integer idPedidos) throws ValidationException {
        if (idPedidos == null || idPedidos <= 0) {
            throw new ValidationException("El ID del pedido debe ser un número positivo");
        }
        this.idPedidos = idPedidos;
    }

    public Integer getIdUsuarios() {
        return idUsuarios;
    }

    public void setIdUsuarios(Integer idUsuarios) throws ValidationException {
        if (idUsuarios == null || idUsuarios <= 0) {
            throw new ValidationException("El ID del usuario debe ser un número positivo");
        }
        this.idUsuarios = idUsuarios;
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

    public Integer getIdDireccion() {
        return idDireccion;
    }

    public void setIdDireccion(Integer idDireccion) throws ValidationException {
        if (idDireccion == null || idDireccion <= 0) {
            throw new ValidationException("El ID de la dirección debe ser un número positivo");
        }
        this.idDireccion = idDireccion;
    }

    public Integer getRepartidorId() {
        return repartidorId;
    }

    public void setRepartidorId(Integer repartidorId) throws ValidationException {
        if (repartidorId != null && repartidorId <= 0) {
            throw new ValidationException("El ID del repartidor debe ser un número positivo");
        }
        this.repartidorId = repartidorId;
    }

    public LocalDateTime getFechaPedido() {
        return fechaPedido;
    }

    public void setFechaPedido(LocalDateTime fechaPedido) throws ValidationException {
        if (fechaPedido == null) {
            throw new ValidationException("La fecha del pedido no puede ser nula");
        }
        if (fechaPedido.isAfter(LocalDateTime.now())) {
            throw new ValidationException("La fecha del pedido no puede ser futura");
        }
        this.fechaPedido = fechaPedido;
    }

    public Double getTotal() {
        return total;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones != null ? observaciones.trim() : null;
    }

    public Double getCostoEnvio() {
        return costoEnvio;
    }

    public void setCostoEnvio(Double costoEnvio) throws ValidationException {
        if (costoEnvio != null && costoEnvio < 0) {
            throw new ValidationException("El costo de envío no puede ser negativo");
        }
        this.costoEnvio = costoEnvio != null ? Math.round(costoEnvio * 100.0) / 100.0 : 0.0;
        calcularTotal();
    }

    public Double getPropina() {
        return propina;
    }

    public void setPropina(Double propina) throws ValidationException {
        if (propina != null && propina < 0) {
            throw new ValidationException("La propina no puede ser negativa");
        }
        this.propina = propina != null ? Math.round(propina * 100.0) / 100.0 : 0.0;
        calcularTotal();
    }

    public List<DetallePedido> getDetalles() {
        return new ArrayList<>(detalles);
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
        if (usuario != null) {
            this.idUsuarios = usuario.getUsuariosId();
        }
    }

    public Repartidor getRepartidor() {
        return repartidor;
    }

    public void setRepartidor(Repartidor repartidor) {
        this.repartidor = repartidor;
        if (repartidor != null) {
            this.repartidorId = repartidor.getRepartidorId();
        }
    }

    public Direccion getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(Direccion direccionEntrega) {
        this.direccionEntrega = direccionEntrega;
        if (direccionEntrega != null) {
            this.idDireccion = direccionEntrega.getIdDireccion();
        }
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
        if (proveedor != null) {
            this.idProveedor = proveedor.getProveedoresId();
        }
    }

    /**
     * Agrega un detalle al pedido
     */
    public void agregarDetalle(DetallePedido detalle) throws ValidationException {
        if (detalle == null) {
            throw new ValidationException("El detalle no puede ser nulo");
        }
        if (this.estado != EstadoPedido.PENDIENTE) {
            throw new ValidationException("No se pueden agregar productos a un pedido que no está pendiente");
        }
        
        // Verificar si ya existe un detalle con el mismo producto
        DetallePedido detalleExistente = buscarDetallePorProducto(detalle.getProductoId());
        if (detalleExistente != null) {
            // Si existe, incrementar la cantidad
            detalleExistente.incrementarCantidad(detalle.getCantidad());
        } else {
            this.detalles.add(detalle);
        }
        calcularTotal();
    }

    /**
     * Elimina un detalle del pedido
     */
    public void eliminarDetalle(DetallePedido detalle) throws ValidationException {
        if (this.estado != EstadoPedido.PENDIENTE) {
            throw new ValidationException("No se pueden eliminar productos de un pedido que no está pendiente");
        }
        this.detalles.remove(detalle);
        calcularTotal();
    }

    /**
     * Busca un detalle por ID de producto
     */
    private DetallePedido buscarDetallePorProducto(Integer productoId) {
        return detalles.stream()
                .filter(d -> d.getProductoId().equals(productoId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Calcula el total del pedido
     */
    private void calcularTotal() {
        double subtotal = detalles.stream()
                .mapToDouble(DetallePedido::getSubtotal)
                .sum();
        
        this.total = Math.round((subtotal + this.costoEnvio + this.propina) * 100.0) / 100.0;
    }

    /**
     * Recalcula el total del pedido
     */
    public void recalcularTotal() {
        calcularTotal();
    }

    /**
     * Obtiene el subtotal (sin envío ni propina)
     */
    public double getSubtotal() {
        return detalles.stream()
                .mapToDouble(DetallePedido::getSubtotal)
                .sum();
    }

    /**
     * Obtiene la cantidad total de productos
     */
    public int getCantidadTotalProductos() {
        return detalles.stream()
                .mapToInt(DetallePedido::getCantidad)
                .sum();
    }

    /**
     * Verifica si el pedido tiene productos
     */
    public boolean tieneProductos() {
        return !detalles.isEmpty();
    }

    /**
     * Métodos para cambiar el estado del pedido
     */
    public void confirmar() throws ValidationException {
        if (this.estado != EstadoPedido.PENDIENTE) {
            throw new ValidationException("Solo se pueden confirmar pedidos pendientes");
        }
        if (!tieneProductos()) {
            throw new ValidationException("No se puede confirmar un pedido sin productos");
        }
        this.estado = EstadoPedido.CONFIRMADO;
    }

    public void iniciarPreparacion() throws ValidationException {
        if (this.estado != EstadoPedido.CONFIRMADO) {
            throw new ValidationException("Solo se pueden preparar pedidos confirmados");
        }
        this.estado = EstadoPedido.EN_PREPARACION;
    }

    public void enviar() throws ValidationException {
        if (this.estado != EstadoPedido.EN_PREPARACION) {
            throw new ValidationException("Solo se pueden enviar pedidos que están en preparación");
        }
        if (this.repartidorId == null) {
            throw new ValidationException("El pedido debe tener un repartidor asignado");
        }
        this.estado = EstadoPedido.EN_CAMINO;
    }

    public void entregar() throws ValidationException {
        if (this.estado != EstadoPedido.EN_CAMINO) {
            throw new ValidationException("Solo se pueden entregar pedidos que están en camino");
        }
        this.estado = EstadoPedido.ENTREGADO;
    }

    public void cancelar() throws ValidationException {
        if (this.estado == EstadoPedido.ENTREGADO) {
            throw new ValidationException("No se puede cancelar un pedido ya entregado");
        }
        this.estado = EstadoPedido.CANCELADO;
    }

    /**
     * Formatea la fecha del pedido
     */
    public String getFechaFormateada() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return fechaPedido.format(formatter);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pedido pedido = (Pedido) o;
        return Objects.equals(idPedidos, pedido.idPedidos);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPedidos);
    }

    @Override
    public String toString() {
        return "Pedido{" +
                "idPedidos=" + idPedidos +
                ", fecha=" + getFechaFormateada() +
                ", estado=" + estado +
                ", total=" + total +
                ", productos=" + detalles.size() +
                ", repartidor=" + (repartidorId != null ? repartidorId : "SIN_ASIGNAR") +
                '}';
    }
}
