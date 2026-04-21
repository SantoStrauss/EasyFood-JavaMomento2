package repository;

import domain.entities.Repartidor;
import domain.enums.EstadoRepartidor;
import domain.enums.TipoVehiculo;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.ValidationException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Repositorio para gestionar repartidores (Patrón Singleton)
 */
public class RepartidorRepository implements IRepository<Repartidor, Integer> {
    
    private static RepartidorRepository instance;
    private final List<Repartidor> repartidores;
    private Integer nextId;

    private RepartidorRepository() {
        this.repartidores = new ArrayList<>();
        this.nextId = 1;
    }

    public static synchronized RepartidorRepository getInstance() {
        if (instance == null) {
            instance = new RepartidorRepository();
        }
        return instance;
    }

    @Override
    public Repartidor save(Repartidor repartidor) throws ValidationException {
        if (repartidor == null) {
            throw new ValidationException("El repartidor no puede ser nulo");
        }
        
        // Verificar si la placa ya existe
        if (existePlaca(repartidor.getPlaca(), null)) {
            throw new ValidationException("Ya existe un repartidor con la placa: " + repartidor.getPlaca());
        }
        
        if (repartidor.getRepartidorId() == null) {
            repartidor.setRepartidorId(nextId++);
        } else {
            if (repartidor.getRepartidorId() >= nextId) {
                nextId = repartidor.getRepartidorId() + 1;
            }
        }
        
        repartidores.add(repartidor);
        return repartidor;
    }

    @Override
    public Optional<Repartidor> findById(Integer id) {
        return repartidores.stream()
                .filter(r -> r.getRepartidorId().equals(id))
                .findFirst();
    }

    @Override
    public List<Repartidor> findAll() {
        return new ArrayList<>(repartidores);
    }

    @Override
    public Repartidor update(Repartidor repartidor) throws ValidationException, EntityNotFoundException {
        if (repartidor == null) {
            throw new ValidationException("El repartidor no puede ser nulo");
        }
        if (repartidor.getRepartidorId() == null) {
            throw new ValidationException("El repartidor debe tener un ID para ser actualizado");
        }
        
        Repartidor existente = findById(repartidor.getRepartidorId())
                .orElseThrow(() -> new EntityNotFoundException("Repartidor", repartidor.getRepartidorId()));
        
        // Verificar si la placa ya existe en otro repartidor
        if (existePlaca(repartidor.getPlaca(), repartidor.getRepartidorId())) {
            throw new ValidationException("Ya existe otro repartidor con la placa: " + repartidor.getPlaca());
        }
        
        existente.setNombre(repartidor.getNombre());
        existente.setPlaca(repartidor.getPlaca());
        existente.setContrasena(repartidor.getContrasena());
        existente.setNumeroPase(repartidor.getNumeroPase());
        existente.setTelefono(repartidor.getTelefono());
        existente.setTipoVehiculo(repartidor.getTipoVehiculo());
        existente.setEstado(repartidor.getEstado());
        
        return existente;
    }

    @Override
    public void deleteById(Integer id) throws EntityNotFoundException {
        Repartidor repartidor = findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Repartidor", id));
        repartidores.remove(repartidor);
    }

    @Override
    public boolean existsById(Integer id) {
        return repartidores.stream()
                .anyMatch(r -> r.getRepartidorId().equals(id));
    }

    @Override
    public long count() {
        return repartidores.size();
    }

    @Override
    public void deleteAll() {
        repartidores.clear();
        nextId = 1;
    }

    /**
     * Verifica si existe una placa (excluyendo un ID específico)
     */
    private boolean existePlaca(String placa, Integer excludeId) {
        return repartidores.stream()
                .filter(r -> excludeId == null || !r.getRepartidorId().equals(excludeId))
                .anyMatch(r -> r.getPlaca().equalsIgnoreCase(placa));
    }

    /**
     * Busca un repartidor por placa
     */
    public Optional<Repartidor> findByPlaca(String placa) {
        return repartidores.stream()
                .filter(r -> r.getPlaca().equalsIgnoreCase(placa))
                .findFirst();
    }

    /**
     * Busca repartidores por estado
     */
    public List<Repartidor> findByEstado(EstadoRepartidor estado) {
        return repartidores.stream()
                .filter(r -> r.getEstado() == estado)
                .collect(Collectors.toList());
    }

    /**
     * Busca repartidores disponibles
     */
    public List<Repartidor> findDisponibles() {
        return findByEstado(EstadoRepartidor.DISPONIBLE);
    }

    /**
     * Busca repartidores por tipo de vehículo
     */
    public List<Repartidor> findByTipoVehiculo(TipoVehiculo tipoVehiculo) {
        return repartidores.stream()
                .filter(r -> r.getTipoVehiculo() == tipoVehiculo)
                .collect(Collectors.toList());
    }

    /**
     * Busca repartidores por nombre (búsqueda parcial)
     */
    public List<Repartidor> findByNombreContaining(String nombre) {
        return repartidores.stream()
                .filter(r -> r.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Busca el mejor repartidor disponible basado en calificación
     */
    public Optional<Repartidor> findMejorDisponible() {
        return repartidores.stream()
                .filter(Repartidor::estaDisponible)
                .max(Comparator.comparing(Repartidor::getCalificacionPromedio));
    }

    /**
     * Busca repartidores con calificación mayor a un valor
     */
    public List<Repartidor> findByCalificacionMayorA(double calificacion) {
        return repartidores.stream()
                .filter(r -> r.getCalificacionPromedio() > calificacion)
                .collect(Collectors.toList());
    }

    /**
     * Autentica un repartidor
     */
    public Optional<Repartidor> autenticar(String numeroPase, String contrasena) {
        return repartidores.stream()
                .filter(r -> r.getNumeroPase().equals(numeroPase) && r.getContrasena().equals(contrasena))
                .findFirst();
    }

    /**
     * Obtiene estadísticas de repartidores por estado
     */
    public long countByEstado(EstadoRepartidor estado) {
        return repartidores.stream()
                .filter(r -> r.getEstado() == estado)
                .count();
    }
}
