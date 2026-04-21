package utils;

import domain.entities.*;
import domain.enums.CategoriaProducto;
import domain.enums.TipoVehiculo;
import domain.exceptions.ValidationException;

/**
 * Factory para crear entidades del dominio (Patrón Factory)
 * Centraliza la creación de objetos y aplica validaciones
 */
public class EntityFactory {
    
    private static EntityFactory instance;

    // Constructor privado (Singleton)
    private EntityFactory() {
    }

    // Obtener instancia única
    public static synchronized EntityFactory getInstance() {
        if (instance == null) {
            instance = new EntityFactory();
        }
        return instance;
    }

    /**
     * Crea un nuevo Usuario
     */
    public Usuario crearUsuario(String nombre, String email, String direccion, String contrasena) 
            throws ValidationException {
        return new Usuario(null, nombre, email, direccion, contrasena);
    }

    /**
     * Crea una nueva Dirección
     */
    public Direccion crearDireccion(Integer usuarioId, String direccion, String ciudad, String barrio) 
            throws ValidationException {
        return new Direccion(null, usuarioId, direccion, ciudad, barrio);
    }

    /**
     * Crea una Dirección con coordenadas
     */
    public Direccion crearDireccionConCoordenadas(Integer usuarioId, String direccion, String ciudad, 
                                                   String barrio, Double latitud, Double longitud) 
            throws ValidationException {
        Direccion dir = new Direccion(null, usuarioId, direccion, ciudad, barrio);
        dir.setLatitud(latitud);
        dir.setLongitud(longitud);
        return dir;
    }

    /**
     * Crea un nuevo Proveedor
     */
    public Proveedor crearProveedor(String nombre, String contacto, String telefono) 
            throws ValidationException {
        return new Proveedor(null, nombre, contacto, telefono);
    }

    /**
     * Crea un Proveedor completo
     */
    public Proveedor crearProveedorCompleto(String nombre, String contacto, String telefono, 
                                           String direccion, String email) 
            throws ValidationException {
        Proveedor proveedor = new Proveedor(null, nombre, contacto, telefono);
        proveedor.setDireccion(direccion);
        proveedor.setEmail(email);
        return proveedor;
    }

    /**
     * Crea un nuevo Producto
     */
    public Producto crearProducto(String nombre, Double precio, String descripcion, 
                                 Integer proveedorId, CategoriaProducto categoria) 
            throws ValidationException {
        return new Producto(null, nombre, precio, descripcion, proveedorId, categoria);
    }

    /**
     * Crea un Producto con stock
     */
    public Producto crearProductoConStock(String nombre, Double precio, String descripcion, 
                                         Integer proveedorId, CategoriaProducto categoria, 
                                         int stockInicial) 
            throws ValidationException {
        Producto producto = new Producto(null, nombre, precio, descripcion, proveedorId, categoria);
        producto.setStock(stockInicial);
        return producto;
    }

    /**
     * Crea un nuevo Repartidor
     */
    public Repartidor crearRepartidor(String nombre, String placa, String contrasena, 
                                     String numeroPase, TipoVehiculo tipoVehiculo) 
            throws ValidationException {
        Repartidor repartidor = new Repartidor(null, nombre, placa, contrasena, numeroPase);
        repartidor.setTipoVehiculo(tipoVehiculo);
        return repartidor;
    }

    /**
     * Crea un Repartidor con teléfono
     */
    public Repartidor crearRepartidorConTelefono(String nombre, String placa, String contrasena, 
                                                String numeroPase, TipoVehiculo tipoVehiculo, 
                                                String telefono) 
            throws ValidationException {
        Repartidor repartidor = crearRepartidor(nombre, placa, contrasena, numeroPase, tipoVehiculo);
        repartidor.setTelefono(telefono);
        return repartidor;
    }

    /**
     * Crea un nuevo Pedido
     */
    public Pedido crearPedido(Integer usuarioId, Integer proveedorId, Integer direccionId) 
            throws ValidationException {
        return new Pedido(null, usuarioId, proveedorId, direccionId);
    }

    /**
     * Crea un DetallePedido
     */
    public DetallePedido crearDetallePedido(Integer pedidoId, Integer productoId, 
                                           int cantidad, Double precioUnitario) 
            throws ValidationException {
        return new DetallePedido(null, pedidoId, productoId, cantidad, precioUnitario);
    }

    /**
     * Crea un DetallePedido con producto
     */
    public DetallePedido crearDetallePedidoConProducto(Integer pedidoId, Producto producto, int cantidad) 
            throws ValidationException {
        return new DetallePedido(null, pedidoId, producto, cantidad);
    }

    /**
     * Crea un DetallePedido con observaciones
     */
    public DetallePedido crearDetallePedidoConObservaciones(Integer pedidoId, Producto producto, 
                                                           int cantidad, String observaciones) 
            throws ValidationException {
        DetallePedido detalle = new DetallePedido(null, pedidoId, producto, cantidad);
        detalle.setObservaciones(observaciones);
        return detalle;
    }
}
