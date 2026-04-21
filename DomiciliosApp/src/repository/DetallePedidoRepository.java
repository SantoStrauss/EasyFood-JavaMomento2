package repository;

import domain.entities.DetallePedido;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Repositorio para gestionar detalles de pedidos (Patrón Singleton)
 */
public class DetallePedidoRepository implements IRepository<DetallePedido, Integer> {
    
    private static DetallePedidoRepository instance;
    private final List<DetallePedido> detalles;
    private Integer nextId;

    private DetallePedidoRepository() {
        this.detalles = new ArrayList<>();
        this.nextId = 1;
    }

    public static synchronized DetallePedidoRepository getInstance() {
        if (instance == null) {
            instance = new DetallePedidoRepository();
        }
        return instance;
    }

    @Override
    public DetallePedido save(DetallePedido detalle) throws ValidationException {
        if (detalle == null) {
            throw new ValidationException("El detalle no puede ser nulo");
        }
        
        if (detalle.getDetalleId() == null) {
            detalle.setDetalleId(nextId++);
        } else {
            if (detalle.getDetalleId() >= nextId) {
                nextId = detalle.getDetalleId() + 1;
            }
        }
        
        detalles.add(detalle);
        return detalle;
    }

    @Override
    public Optional<DetallePedido> findById(Integer id) {
        return detalles.stream()
                .filter(d -> d.getDetalleId().equals(id))
                .findFirst();
    }

    @Override
    public List<DetallePedido> findAll() {
        return new ArrayList<>(detalles);
    }

    @Override
    public DetallePedido update(DetallePedido detalle) throws ValidationException, EntityNotFoundException {
        if (detalle == null) {
            throw new ValidationException("El detalle no puede ser nulo");
        }
        if (detalle.getDetalleId() == null) {
            throw new ValidationException("El detalle debe tener un ID para ser actualizado");
        }
        
        DetallePedido existente = findById(detalle.getDetalleId())
                .orElseThrow(() -> new EntityNotFoundException("DetallePedido", detalle.getDetalleId()));
        
        existente.setPedidoId(detalle.getPedidoId());
        existente.setProductoId(detalle.getProductoId());
        existente.setCantidad(detalle.getCantidad());
        existente.setPrecioUnitario(detalle.getPrecioUnitario());
        existente.setObservaciones(detalle.getObservaciones());
        
        return existente;
    }

    @Override
    public void deleteById(Integer id) throws EntityNotFoundException {
        DetallePedido detalle = findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DetallePedido", id));
        detalles.remove(detalle);
    }

    @Override
    public boolean existsById(Integer id) {
        return detalles.stream()
                .anyMatch(d -> d.getDetalleId().equals(id));
    }

    @Override
    public long count() {
        return detalles.size();
    }

    @Override
    public void deleteAll() {
        detalles.clear();
        nextId = 1;
    }

    /**
     * Busca detalles por ID de pedido
     */
    public List<DetallePedido> findByPedidoId(Integer pedidoId) {
        return detalles.stream()
                .filter(d -> d.getPedidoId().equals(pedidoId))
                .collect(Collectors.toList());
    }

    /**
     * Busca detalles por ID de producto
     */
    public List<DetallePedido> findByProductoId(Integer productoId) {
        return detalles.stream()
                .filter(d -> d.getProductoId().equals(productoId))
                .collect(Collectors.toList());
    }

    /**
     * Elimina todos los detalles de un pedido
     */
    public void deleteByPedidoId(Integer pedidoId) {
        detalles.removeIf(d -> d.getPedidoId().equals(pedidoId));
    }

    /**
     * Calcula el total de un pedido sumando los subtotales
     */
    public double calcularTotalPorPedido(Integer pedidoId) {
        return detalles.stream()
                .filter(d -> d.getPedidoId().equals(pedidoId))
                .mapToDouble(DetallePedido::getSubtotal)
                .sum();
    }

    /**
     * Cuenta la cantidad de productos en un pedido
     */
    public int contarProductosPorPedido(Integer pedidoId) {
        return detalles.stream()
                .filter(d -> d.getPedidoId().equals(pedidoId))
                .mapToInt(DetallePedido::getCantidad)
                .sum();
    }
}
