package repository;

import domain.entities.Pedido;
import domain.enums.EstadoPedido;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.ValidationException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Repositorio para gestionar pedidos (Patrón Singleton)
 */
public class PedidoRepository implements IRepository<Pedido, Integer> {
    
    private static PedidoRepository instance;
    private final List<Pedido> pedidos;
    private Integer nextId;

    private PedidoRepository() {
        this.pedidos = new ArrayList<>();
        this.nextId = 1;
    }

    public static synchronized PedidoRepository getInstance() {
        if (instance == null) {
            instance = new PedidoRepository();
        }
        return instance;
    }

    @Override
    public Pedido save(Pedido pedido) throws ValidationException {
        if (pedido == null) {
            throw new ValidationException("El pedido no puede ser nulo");
        }
        
        if (pedido.getIdPedidos() == null) {
            pedido.setIdPedidos(nextId++);
        } else {
            if (pedido.getIdPedidos() >= nextId) {
                nextId = pedido.getIdPedidos() + 1;
            }
        }
        
        pedidos.add(pedido);
        return pedido;
    }

    @Override
    public Optional<Pedido> findById(Integer id) {
        return pedidos.stream()
                .filter(p -> p.getIdPedidos().equals(id))
                .findFirst();
    }

    @Override
    public List<Pedido> findAll() {
        return new ArrayList<>(pedidos);
    }

    @Override
    public Pedido update(Pedido pedido) throws ValidationException, EntityNotFoundException {
        if (pedido == null) {
            throw new ValidationException("El pedido no puede ser nulo");
        }
        if (pedido.getIdPedidos() == null) {
            throw new ValidationException("El pedido debe tener un ID para ser actualizado");
        }
        
        Pedido existente = findById(pedido.getIdPedidos())
                .orElseThrow(() -> new EntityNotFoundException("Pedido", pedido.getIdPedidos()));
        
        existente.setIdUsuarios(pedido.getIdUsuarios());
        existente.setIdProveedor(pedido.getIdProveedor());
        existente.setIdDireccion(pedido.getIdDireccion());
        existente.setRepartidorId(pedido.getRepartidorId());
        existente.setEstado(pedido.getEstado());
        existente.setObservaciones(pedido.getObservaciones());
        existente.setCostoEnvio(pedido.getCostoEnvio());
        existente.setPropina(pedido.getPropina());
        
        return existente;
    }

    @Override
    public void deleteById(Integer id) throws EntityNotFoundException {
        Pedido pedido = findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pedido", id));
        pedidos.remove(pedido);
    }

    @Override
    public boolean existsById(Integer id) {
        return pedidos.stream()
                .anyMatch(p -> p.getIdPedidos().equals(id));
    }

    @Override
    public long count() {
        return pedidos.size();
    }

    @Override
    public void deleteAll() {
        pedidos.clear();
        nextId = 1;
    }

    /**
     * Busca pedidos por ID de usuario
     */
    public List<Pedido> findByUsuarioId(Integer usuarioId) {
        return pedidos.stream()
                .filter(p -> p.getIdUsuarios().equals(usuarioId))
                .sorted(Comparator.comparing(Pedido::getFechaPedido).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Busca pedidos por ID de repartidor
     */
    public List<Pedido> findByRepartidorId(Integer repartidorId) {
        return pedidos.stream()
                .filter(p -> p.getRepartidorId() != null && p.getRepartidorId().equals(repartidorId))
                .sorted(Comparator.comparing(Pedido::getFechaPedido).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Busca pedidos por estado
     */
    public List<Pedido> findByEstado(EstadoPedido estado) {
        return pedidos.stream()
                .filter(p -> p.getEstado() == estado)
                .sorted(Comparator.comparing(Pedido::getFechaPedido).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Busca pedidos por ID de proveedor
     */
    public List<Pedido> findByProveedorId(Integer proveedorId) {
        return pedidos.stream()
                .filter(p -> p.getIdProveedor().equals(proveedorId))
                .sorted(Comparator.comparing(Pedido::getFechaPedido).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Busca pedidos por rango de fechas
     */
    public List<Pedido> findByFechaBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return pedidos.stream()
                .filter(p -> !p.getFechaPedido().isBefore(fechaInicio) && 
                            !p.getFechaPedido().isAfter(fechaFin))
                .sorted(Comparator.comparing(Pedido::getFechaPedido).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Busca pedidos pendientes de asignación de repartidor
     */
    public List<Pedido> findPendientesAsignacion() {
        return pedidos.stream()
                .filter(p -> p.getRepartidorId() == null && 
                            (p.getEstado() == EstadoPedido.CONFIRMADO || 
                             p.getEstado() == EstadoPedido.EN_PREPARACION))
                .sorted(Comparator.comparing(Pedido::getFechaPedido))
                .collect(Collectors.toList());
    }

    /**
     * Busca pedidos activos (no entregados ni cancelados)
     */
    public List<Pedido> findActivos() {
        return pedidos.stream()
                .filter(p -> p.getEstado() != EstadoPedido.ENTREGADO && 
                            p.getEstado() != EstadoPedido.CANCELADO)
                .sorted(Comparator.comparing(Pedido::getFechaPedido).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Calcula el total de ventas por estado
     */
    public double calcularTotalVentasPorEstado(EstadoPedido estado) {
        return pedidos.stream()
                .filter(p -> p.getEstado() == estado)
                .mapToDouble(Pedido::getTotal)
                .sum();
    }

    /**
     * Calcula el total de ventas en un rango de fechas
     */
    public double calcularTotalVentasPorFecha(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return pedidos.stream()
                .filter(p -> !p.getFechaPedido().isBefore(fechaInicio) && 
                            !p.getFechaPedido().isAfter(fechaFin))
                .filter(p -> p.getEstado() == EstadoPedido.ENTREGADO)
                .mapToDouble(Pedido::getTotal)
                .sum();
    }

    /**
     * Cuenta pedidos por estado
     */
    public long countByEstado(EstadoPedido estado) {
        return pedidos.stream()
                .filter(p -> p.getEstado() == estado)
                .count();
    }

    /**
     * Obtiene el pedido más reciente de un usuario
     */
    public Optional<Pedido> findUltimoPedidoUsuario(Integer usuarioId) {
        return pedidos.stream()
                .filter(p -> p.getIdUsuarios().equals(usuarioId))
                .max(Comparator.comparing(Pedido::getFechaPedido));
    }
}
