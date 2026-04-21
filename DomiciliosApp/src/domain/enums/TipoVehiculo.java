package domain.enums;

/**
 * Enumeración que representa los tipos de vehículos de los repartidores
 */
public enum TipoVehiculo {
    BICICLETA("Bicicleta", 5.0),
    MOTO("Motocicleta", 15.0),
    CARRO("Automóvil", 25.0),
    A_PIE("A pie", 2.0);

    private final String descripcion;
    private final double velocidadPromedio; // km/h

    TipoVehiculo(String descripcion, double velocidadPromedio) {
        this.descripcion = descripcion;
        this.velocidadPromedio = velocidadPromedio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getVelocidadPromedio() {
        return velocidadPromedio;
    }

    @Override
    public String toString() {
        return this.name() + " - " + this.descripcion + " (Velocidad: " + velocidadPromedio + " km/h)";
    }
}
