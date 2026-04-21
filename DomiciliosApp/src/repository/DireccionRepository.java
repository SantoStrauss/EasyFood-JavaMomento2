package repository;

import domain.entities.Direccion;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Repositorio para gestionar direcciones (Patrón Singleton)
 */
public class DireccionRepository implements IRepository<Direccion, Integer> {
    
    private static DireccionRepository instance;
    private final List<Direccion> direcciones;
    private Integer nextId;

    private DireccionRepository() {
        this.direcciones = new ArrayList<>();
        this.nextId = 1;
    }

    public static synchronized DireccionRepository getInstance() {
        if (instance == null) {
            instance = new DireccionRepository();
        }
        return instance;
    }

    @Override
    public Direccion save(Direccion direccion) throws ValidationException {
        if (direccion == null) {
            throw new ValidationException("La dirección no puede ser nula");
        }
        
        if (direccion.getIdDireccion() == null) {
            direccion.setIdDireccion(nextId++);
        } else {
            if (direccion.getIdDireccion() >= nextId) {
                nextId = direccion.getIdDireccion() + 1;
            }
        }
        
        direcciones.add(direccion);
        return direccion;
    }

    @Override
    public Optional<Direccion> findById(Integer id) {
        return direcciones.stream()
                .filter(d -> d.getIdDireccion().equals(id))
                .findFirst();
    }

    @Override
    public List<Direccion> findAll() {
        return new ArrayList<>(direcciones);
    }

    @Override
    public Direccion update(Direccion direccion) throws ValidationException, EntityNotFoundException {
        if (direccion == null) {
            throw new ValidationException("La dirección no puede ser nula");
        }
        if (direccion.getIdDireccion() == null) {
            throw new ValidationException("La dirección debe tener un ID para ser actualizada");
        }
        
        Direccion existente = findById(direccion.getIdDireccion())
                .orElseThrow(() -> new EntityNotFoundException("Dirección", direccion.getIdDireccion()));
        
        existente.setIdUsuario(direccion.getIdUsuario());
        existente.setDireccion(direccion.getDireccion());
        existente.setCiudad(direccion.getCiudad());
        existente.setBarrio(direccion.getBarrio());
        existente.setReferencias(direccion.getReferencias());
        existente.setLatitud(direccion.getLatitud());
        existente.setLongitud(direccion.getLongitud());
        
        return existente;
    }

    @Override
    public void deleteById(Integer id) throws EntityNotFoundException {
        Direccion direccion = findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Dirección", id));
        direcciones.remove(direccion);
    }

    @Override
    public boolean existsById(Integer id) {
        return direcciones.stream()
                .anyMatch(d -> d.getIdDireccion().equals(id));
    }

    @Override
    public long count() {
        return direcciones.size();
    }

    @Override
    public void deleteAll() {
        direcciones.clear();
        nextId = 1;
    }

    /**
     * Busca direcciones por ID de usuario
     */
    public List<Direccion> findByUsuarioId(Integer usuarioId) {
        return direcciones.stream()
                .filter(d -> d.getIdUsuario().equals(usuarioId))
                .collect(Collectors.toList());
    }

    /**
     * Busca direcciones por ciudad
     */
    public List<Direccion> findByCiudad(String ciudad) {
        return direcciones.stream()
                .filter(d -> d.getCiudad().equalsIgnoreCase(ciudad))
                .collect(Collectors.toList());
    }

    /**
     * Busca direcciones por barrio
     */
    public List<Direccion> findByBarrio(String barrio) {
        return direcciones.stream()
                .filter(d -> d.getBarrio().equalsIgnoreCase(barrio))
                .collect(Collectors.toList());
    }
}
