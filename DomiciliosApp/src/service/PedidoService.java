package service;

import domain.entities.*;
import domain.enums.EstadoPedido;
import domain.exceptions.BusinessException;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.ValidationException;
import repository.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para gestionar la lógica de negocio de pedidos
 */
public class PedidoService {
    
    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final RepartidorRepository repartidorRepository;
    private final DireccionRepository direccionRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final ProveedorRepository proveedorRepository;

    public PedidoService() {
        this.pedidoRepository = PedidoRepository.getInstance();
        this.usuarioRepository = UsuarioRepository.getInstance();
        this.productoRepository = ProductoRepository.getInstance();
        this.repartidorRepository = RepartidorRepository.getInstance();
        this.direccionRepository = DireccionRepository.getInstance();
        this.detallePedidoRepository = DetallePedidoRepository.getInstance();
        this.proveedorRepository = ProveedorRepository.getInstance();
    }

    /**
     * Crea un nuevo pedido
     */
    public Pedido crearPedido(Integer usuarioId, Integer proveedorId, Integer direccionId) 
            throws ValidationException, EntityNotFoundException {
        // Verificar que el usuario existe
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario", usuarioId));
        
        // Verificar que el proveedor existe
        Proveedor proveedor = proveedorRepository.findById(proveedorId)
                .orElseThrow(() -> new EntityNotFoundException("Proveedor", proveedorId));
        
        // Verificar que la dirección existe
        Direccion direccion = direccionRepository.findById(direccionId)
                .orElseThrow(() -> new EntityNotFoundException("Dirección", direccionId));
        
        Pedido pedido = new Pedido(null, usuarioId, proveedorId, direccionId);
        pedido.setUsuario(usuario);
        pedido.setProveedor(proveedor);
        pedido.setDireccionEntrega(direccion);
        
        return pedidoRepository.save(pedido);
    }

    /**
     * Busca un pedido por ID
     */
    public Pedido buscarPorId(Integer id) throws EntityNotFoundException {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pedido", id));
    }

    /**
     * Obtiene todos los pedidos
     */
    public List<Pedido> obtenerTodos() {
        return pedidoRepository.findAll();
    }

    /**
     * Actualiza un pedido
     */
    public Pedido actualizarPedido(Pedido pedido) throws ValidationException, EntityNotFoundException {
        return pedidoRepository.update(pedido);
    }

    /**
     * Agrega un producto al pedido
     */
    public void agregarProducto(Integer pedidoId, Integer productoId, int cantidad) 
            throws EntityNotFoundException, ValidationException, BusinessException {
        Pedido pedido = buscarPorId(pedidoId);
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new EntityNotFoundException("Producto", productoId));
        
        // Verificar que el pedido esté pendiente
        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new BusinessException("Solo se pueden agregar productos a pedidos pendientes");
        }
        
        // Verificar disponibilidad
        if (!producto.isDisponible()) {
            throw new BusinessException("El producto no está disponible: " + producto.getNombre());
        }
        
        if (!producto.hayStock(cantidad)) {
            throw new BusinessException("No hay suficiente stock del producto: " + producto.getNombre());
        }
        
        // Crear el detalle
        DetallePedido detalle = new DetallePedido(null, pedidoId, producto, cantidad);
        detallePedidoRepository.save(detalle);
        
        // Agregar al pedido
        pedido.agregarDetalle(detalle);
        
        // Actualizar el pedido
        pedidoRepository.update(pedido);
    }

    /**
     * Elimina un producto del pedido
     */
    public void eliminarProducto(Integer pedidoId, Integer detalleId) 
            throws EntityNotFoundException, ValidationException, BusinessException {
        Pedido pedido = buscarPorId(pedidoId);
        DetallePedido detalle = detallePedidoRepository.findById(detalleId)
                .orElseThrow(() -> new EntityNotFoundException("DetallePedido", detalleId));
        
        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new BusinessException("Solo se pueden eliminar productos de pedidos pendientes");
        }
        
        pedido.eliminarDetalle(detalle);
        detallePedidoRepository.deleteById(detalleId);
        pedidoRepository.update(pedido);
    }

    /**
     * Confirma un pedido
     */
    public void confirmarPedido(Integer pedidoId) 
            throws EntityNotFoundException, ValidationException, BusinessException {
        Pedido pedido = buscarPorId(pedidoId);
        
        if (!pedido.tieneProductos()) {
            throw new BusinessException("No se puede confirmar un pedido sin productos");
        }
        
        // Reducir el stock de los productos
        for (DetallePedido detalle : pedido.getDetalles()) {
            Producto producto = productoRepository.findById(detalle.getProductoId())
                    .orElseThrow(() -> new EntityNotFoundException("Producto", detalle.getProductoId()));
            producto.reducirStock(detalle.getCantidad());
            productoRepository.update(producto);
        }
        
        pedido.confirmar();
        pedidoRepository.update(pedido);
        
        // Agregar al historial del usuario
        Usuario usuario = usuarioRepository.findById(pedido.getIdUsuarios())
                .orElseThrow(() -> new EntityNotFoundException("Usuario", pedido.getIdUsuarios()));
        usuario.agregarPedido(pedido);
    }

    /**
     * Asigna un repartidor al pedido
     */
    public void asignarRepartidor(Integer pedidoId, Integer repartidorId) 
            throws EntityNotFoundException, ValidationException, BusinessException {
        Pedido pedido = buscarPorId(pedidoId);
        Repartidor repartidor = repartidorRepository.findById(repartidorId)
                .orElseThrow(() -> new EntityNotFoundException("Repartidor", repartidorId));
        
        if (!repartidor.estaDisponible()) {
            throw new BusinessException("El repartidor no está disponible");
        }
        
        if (pedido.getEstado() != EstadoPedido.CONFIRMADO && 
            pedido.getEstado() != EstadoPedido.EN_PREPARACION) {
            throw new BusinessException("Solo se pueden asignar repartidores a pedidos confirmados o en preparación");
        }
        
        // Asignar repartidor
        pedido.setRepartidorId(repartidorId);
        pedido.setRepartidor(repartidor);
        pedidoRepository.update(pedido);
        
        // Asignar pedido al repartidor
        repartidor.asignarPedido(pedido);
        repartidorRepository.update(repartidor);
    }

    /**
     * Inicia la preparación del pedido
     */
    public void iniciarPreparacion(Integer pedidoId) 
            throws EntityNotFoundException, ValidationException {
        Pedido pedido = buscarPorId(pedidoId);
        pedido.iniciarPreparacion();
        pedidoRepository.update(pedido);
    }

    /**
     * Envía el pedido
     */
    public void enviarPedido(Integer pedidoId) 
            throws EntityNotFoundException, ValidationException {
        Pedido pedido = buscarPorId(pedidoId);
        pedido.enviar();
        pedidoRepository.update(pedido);
    }

    /**
     * Entrega el pedido
     */
    public void entregarPedido(Integer pedidoId) 
            throws EntityNotFoundException, ValidationException {
        Pedido pedido = buscarPorId(pedidoId);
        
        // Marcar como entregado
        pedido.entregar();
        pedidoRepository.update(pedido);
        
        // Completar el pedido en el repartidor
        if (pedido.getRepartidor() != null) {
            pedido.getRepartidor().completarPedido(pedido);
            repartidorRepository.update(pedido.getRepartidor());
        }
    }

    /**
     * Cancela el pedido
     */
    public void cancelarPedido(Integer pedidoId) 
            throws EntityNotFoundException, ValidationException, BusinessException {
        Pedido pedido = buscarPorId(pedidoId);
        
        // Si ya fue confirmado, devolver el stock
        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            for (DetallePedido detalle : pedido.getDetalles()) {
                Producto producto = productoRepository.findById(detalle.getProductoId())
                        .orElseThrow(() -> new EntityNotFoundException("Producto", detalle.getProductoId()));
                producto.agregarStock(detalle.getCantidad());
                productoRepository.update(producto);
            }
        }
        
        pedido.cancelar();
        pedidoRepository.update(pedido);
    }

    /**
     * Establece el costo de envío
     */
    public void establecerCostoEnvio(Integer pedidoId, Double costo) 
            throws EntityNotFoundException, ValidationException {
        Pedido pedido = buscarPorId(pedidoId);
        pedido.setCostoEnvio(costo);
        pedidoRepository.update(pedido);
    }

    /**
     * Establece la propina
     */
    public void establecerPropina(Integer pedidoId, Double propina) 
            throws EntityNotFoundException, ValidationException {
        Pedido pedido = buscarPorId(pedidoId);
        pedido.setPropina(propina);
        pedidoRepository.update(pedido);
    }

    /**
     * Obtiene los pedidos de un usuario
     */
    public List<Pedido> obtenerPedidosUsuario(Integer usuarioId) throws EntityNotFoundException {
        // Verificar que el usuario existe
        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario", usuarioId));
        
        return pedidoRepository.findByUsuarioId(usuarioId);
    }

    /**
     * Obtiene los pedidos de un repartidor
     */
    public List<Pedido> obtenerPedidosRepartidor(Integer repartidorId) throws EntityNotFoundException {
        // Verificar que el repartidor existe
        repartidorRepository.findById(repartidorId)
                .orElseThrow(() -> new EntityNotFoundException("Repartidor", repartidorId));
        
        return pedidoRepository.findByRepartidorId(repartidorId);
    }

    /**
     * Obtiene pedidos por estado
     */
    public List<Pedido> obtenerPorEstado(EstadoPedido estado) {
        return pedidoRepository.findByEstado(estado);
    }

    /**
     * Obtiene pedidos activos
     */
    public List<Pedido> obtenerActivos() {
        return pedidoRepository.findActivos();
    }

    /**
     * Obtiene pedidos pendientes de asignación
     */
    public List<Pedido> obtenerPendientesAsignacion() {
        return pedidoRepository.findPendientesAsignacion();
    }

    /**
     * Calcula el total de ventas por estado
     */
    public double calcularTotalVentasPorEstado(EstadoPedido estado) {
        return pedidoRepository.calcularTotalVentasPorEstado(estado);
    }

    /**
     * Calcula el total de ventas en un rango de fechas
     */
    public double calcularTotalVentasPorFecha(LocalDateTime inicio, LocalDateTime fin) {
        return pedidoRepository.calcularTotalVentasPorFecha(inicio, fin);
    }

    /**
     * Obtiene el total de pedidos
     */
    public long contarPedidos() {
        return pedidoRepository.count();
    }

    /**
     * Obtiene el total de pedidos por estado
     */
    public long contarPorEstado(EstadoPedido estado) {
        return pedidoRepository.countByEstado(estado);
    }

    /**
     * Obtiene los detalles de un pedido
     */
    public List<DetallePedido> obtenerDetalles(Integer pedidoId) throws EntityNotFoundException {
        buscarPorId(pedidoId); // Verificar que existe
        return detallePedidoRepository.findByPedidoId(pedidoId);
    }
}
