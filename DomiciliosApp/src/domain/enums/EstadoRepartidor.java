package domain.enums;

/**
 * Enumeración que representa los estados de disponibilidad de un repartidor
 */
public enum EstadoRepartidor {
    DISPONIBLE("Repartidor disponible para asignación"),
    OCUPADO("Repartidor en servicio"),
    DESCONECTADO("Repartidor fuera de servicio"),
    EN_PAUSA("Repartidor en pausa");

    private final String descripcion;

    EstadoRepartidor(String descripcion) {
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
