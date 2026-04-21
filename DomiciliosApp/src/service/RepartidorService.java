package service;

import domain.entities.Pedido;
import domain.entities.Repartidor;
import domain.enums.EstadoRepartidor;
import domain.enums.TipoVehiculo;
import domain.exceptions.BusinessException;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.ValidationException;
import repository.RepartidorRepository;

import java.util.List;
import java.util.Optional;

/**
 * Servicio para gestionar la lógica de negocio de repartidores
 */
public class RepartidorService {
    
    private final RepartidorRepository repartidorRepository;

    public RepartidorService() {
        this.repartidorRepository = RepartidorRepository.getInstance();
    }

    /**
     * Registra un nuevo repartidor
     */
    public Repartidor registrarRepartidor(String nombre, String placa, String contrasena, 
                                         String numeroPase, TipoVehiculo tipoVehiculo) 
            throws ValidationException {
        Repartidor repartidor = new Repartidor(null, nombre, placa, contrasena, numeroPase);
        repartidor.setTipoVehiculo(tipoVehiculo);
        return repartidorRepository.save(repartidor);
    }

    /**
     * Busca un repartidor por ID
     */
    public Repartidor buscarPorId(Integer id) throws EntityNotFoundException {
        return repartidorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Repartidor", id));
    }

    /**
     * Obtiene todos los repartidores
     */
    public List<Repartidor> obtenerTodos() {
        return repartidorRepository.findAll();
    }

    /**
     * Actualiza un repartidor
     */
    public Repartidor actualizarRepartidor(Repartidor repartidor) 
            throws ValidationException, EntityNotFoundException {
        return repartidorRepository.update(repartidor);
    }

    /**
     * Elimina un repartidor
     */
    public void eliminarRepartidor(Integer id) throws EntityNotFoundException, BusinessException {
        Repartidor repartidor = buscarPorId(id);
        
        // Verificar si tiene pedidos activos
        if (repartidor.getCantidadPedidosActivos() > 0) {
            throw new BusinessException("No se puede eliminar un repartidor con pedidos activos");
        }
        
        repartidorRepository.deleteById(id);
    }

    /**
     * Autentica un repartidor
     */
    public Repartidor autenticar(String numeroPase, String contrasena) throws BusinessException {
        Optional<Repartidor> repartidor = repartidorRepository.autenticar(numeroPase, contrasena);
        if (repartidor.isEmpty()) {
            throw new BusinessException("Número de pase o contraseña incorrectos");
        }
        return repartidor.get();
    }

    /**
     * Busca un repartidor por placa
     */
    public Repartidor buscarPorPlaca(String placa) throws EntityNotFoundException {
        return repartidorRepository.findByPlaca(placa)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró un repartidor con la placa: " + placa));
    }

    /**
     * Obtiene repartidores disponibles
     */
    public List<Repartidor> obtenerDisponibles() {
        return repartidorRepository.findDisponibles();
    }

    /**
     * Obtiene repartidores por estado
     */
    public List<Repartidor> obtenerPorEstado(EstadoRepartidor estado) {
        return repartidorRepository.findByEstado(estado);
    }

    /**
     * Obtiene repartidores por tipo de vehículo
     */
    public List<Repartidor> obtenerPorTipoVehiculo(TipoVehiculo tipoVehiculo) {
        return repartidorRepository.findByTipoVehiculo(tipoVehiculo);
    }

    /**
     * Conecta un repartidor (lo marca como disponible)
     */
    public void conectar(Integer repartidorId) throws EntityNotFoundException, ValidationException {
        Repartidor repartidor = buscarPorId(repartidorId);
        repartidor.conectar();
        repartidorRepository.update(repartidor);
    }

    /**
     * Desconecta un repartidor
     */
    public void desconectar(Integer repartidorId) throws EntityNotFoundException, ValidationException {
        Repartidor repartidor = buscarPorId(repartidorId);
        repartidor.desconectar();
        repartidorRepository.update(repartidor);
    }

    /**
     * Pone en pausa un repartidor
     */
    public void tomarPausa(Integer repartidorId) throws EntityNotFoundException, ValidationException {
        Repartidor repartidor = buscarPorId(repartidorId);
        repartidor.tomarPausa();
        repartidorRepository.update(repartidor);
    }

    /**
     * Reanuda un repartidor desde pausa
     */
    public void reanudar(Integer repartidorId) throws EntityNotFoundException, ValidationException {
        Repartidor repartidor = buscarPorId(repartidorId);
        repartidor.reanudar();
        repartidorRepository.update(repartidor);
    }

    /**
     * Asigna un pedido a un repartidor
     */
    public void asignarPedido(Integer repartidorId, Pedido pedido) 
            throws EntityNotFoundException, ValidationException {
        Repartidor repartidor = buscarPorId(repartidorId);
        repartidor.asignarPedido(pedido);
        repartidorRepository.update(repartidor);
    }

    /**
     * Completa un pedido de un repartidor
     */
    public void completarPedido(Integer repartidorId, Pedido pedido) 
            throws EntityNotFoundException, ValidationException {
        Repartidor repartidor = buscarPorId(repartidorId);
        repartidor.completarPedido(pedido);
        repartidorRepository.update(repartidor);
    }

    /**
     * Agrega una calificación a un repartidor
     */
    public void calificar(Integer repartidorId, double calificacion) 
            throws EntityNotFoundException, ValidationException {
        Repartidor repartidor = buscarPorId(repartidorId);
        repartidor.agregarCalificacion(calificacion);
        repartidorRepository.update(repartidor);
    }

    /**
     * Busca el mejor repartidor disponible
     */
    public Repartidor buscarMejorDisponible() throws BusinessException {
        Optional<Repartidor> repartidor = repartidorRepository.findMejorDisponible();
        if (repartidor.isEmpty()) {
            throw new BusinessException("No hay repartidores disponibles en este momento");
        }
        return repartidor.get();
    }

    /**
     * Busca repartidores con calificación mayor a un valor
     */
    public List<Repartidor> buscarPorCalificacion(double calificacionMinima) {
        return repartidorRepository.findByCalificacionMayorA(calificacionMinima);
    }

    /**
     * Calcula el tiempo estimado de entrega
     */
    public int calcularTiempoEstimado(Integer repartidorId, double distanciaKm) 
            throws EntityNotFoundException, ValidationException {
        Repartidor repartidor = buscarPorId(repartidorId);
        return repartidor.calcularTiempoEstimado(distanciaKm);
    }

    /**
     * Obtiene estadísticas de un repartidor
     */
    public String obtenerEstadisticas(Integer repartidorId) throws EntityNotFoundException {
        Repartidor repartidor = buscarPorId(repartidorId);
        StringBuilder stats = new StringBuilder();
        stats.append("=== Estadísticas del Repartidor ===\n");
        stats.append("Nombre: ").append(repartidor.getNombre()).append("\n");
        stats.append("Placa: ").append(repartidor.getPlaca()).append("\n");
        stats.append("Estado: ").append(repartidor.getEstado()).append("\n");
        stats.append("Vehículo: ").append(repartidor.getTipoVehiculo() != null ? 
                                         repartidor.getTipoVehiculo().name() : "SIN_ASIGNAR").append("\n");
        stats.append("Calificación: ").append(String.format("%.1f", repartidor.getCalificacionPromedio()))
             .append(" (").append(repartidor.getTotalCalificaciones()).append(" calificaciones)\n");
        stats.append("Pedidos activos: ").append(repartidor.getCantidadPedidosActivos()).append("\n");
        stats.append("Pedidos completados: ").append(repartidor.getCantidadPedidosCompletados()).append("\n");
        return stats.toString();
    }

    /**
     * Cambia la contraseña de un repartidor
     */
    public void cambiarContrasena(Integer repartidorId, String contrasenaActual, String contrasenaNueva) 
            throws EntityNotFoundException, BusinessException, ValidationException {
        Repartidor repartidor = buscarPorId(repartidorId);
        
        if (!repartidor.getContrasena().equals(contrasenaActual)) {
            throw new BusinessException("La contraseña actual es incorrecta");
        }
        
        repartidor.setContrasena(contrasenaNueva);
        repartidorRepository.update(repartidor);
    }

    /**
     * Obtiene el total de repartidores
     */
    public long contarRepartidores() {
        return repartidorRepository.count();
    }

    /**
     * Obtiene el total de repartidores por estado
     */
    public long contarPorEstado(EstadoRepartidor estado) {
        return repartidorRepository.countByEstado(estado);
    }
}
