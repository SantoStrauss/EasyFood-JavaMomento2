package domain.enums;

/**
 * Enumeración que representa las categorías de productos
 */
public enum CategoriaProducto {
    COMIDA("Alimentos y comida preparada"),
    BEBIDA("Bebidas"),
    POSTRE("Postres y dulces"),
    FARMACIA("Medicamentos y productos farmacéuticos"),
    SUPERMERCADO("Productos de supermercado"),
    TECNOLOGIA("Productos tecnológicos"),
    OTROS("Otros productos");

    private final String descripcion;

    CategoriaProducto(String descripcion) {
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
