package domain.enums;

/**
 * Enumeración que representa los diferentes estados de un pedido
 */
public enum EstadoPedido {
    PENDIENTE("Pedido pendiente de confirmación"),
    CONFIRMADO("Pedido confirmado"),
    EN_PREPARACION("Pedido en preparación"),
    EN_CAMINO("Pedido en camino"),
    ENTREGADO("Pedido entregado"),
    CANCELADO("Pedido cancelado");

    private final String descripcion;

    EstadoPedido(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return this.name() + " - " + this.descripcion;
    }
}
