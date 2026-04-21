package repository;

import domain.entities.Proveedor;
import domain.exceptions.EntityNotFoundException;
import domain.exceptions.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Repositorio para gestionar proveedores (Patrón Singleton)
 */
public class ProveedorRepository implements IRepository<Proveedor, Integer> {
    
    private static ProveedorRepository instance;
    private final List<Proveedor> proveedores;
    private Integer nextId;

    private ProveedorRepository() {
        this.proveedores = new ArrayList<>();
        this.nextId = 1;
    }

    public static synchronized ProveedorRepository getInstance() {
        if (instance == null) {
            instance = new ProveedorRepository();
        }
        return instance;
    }

    @Override
    public Proveedor save(Proveedor proveedor) throws ValidationException {
        if (proveedor == null) {
            throw new ValidationException("El proveedor no puede ser nulo");
        }
        
        if (proveedor.getProveedoresId() == null) {
            proveedor.setProveedoresId(nextId++);
        } else {
            if (proveedor.getProveedoresId() >= nextId) {
                nextId = proveedor.getProveedoresId() + 1;
            }
        }
        
        proveedores.add(proveedor);
        return proveedor;
    }

    @Override
    public Optional<Proveedor> findById(Integer id) {
        return proveedores.stream()
                .filter(p -> p.getProveedoresId().equals(id))
                .findFirst();
    }

    @Override
    public List<Proveedor> findAll() {
        return new ArrayList<>(proveedores);
    }

    @Override
    public Proveedor update(Proveedor proveedor) throws ValidationException, EntityNotFoundException {
        if (proveedor == null) {
            throw new ValidationException("El proveedor no puede ser nulo");
        }
        if (proveedor.getProveedoresId() == null) {
            throw new ValidationException("El proveedor debe tener un ID para ser actualizado");
        }
        
        Proveedor existente = findById(proveedor.getProveedoresId())
                .orElseThrow(() -> new EntityNotFoundException("Proveedor", proveedor.getProveedoresId()));
        
        existente.setNombre(proveedor.getNombre());
        existente.setContacto(proveedor.getContacto());
        existente.setTelefono(proveedor.getTelefono());
        existente.setDireccion(proveedor.getDireccion());
        existente.setEmail(proveedor.getEmail());
        existente.setActivo(proveedor.isActivo());
        
        return existente;
    }

    @Override
    public void deleteById(Integer id) throws EntityNotFoundException {
        Proveedor proveedor = findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Proveedor", id));
        proveedores.remove(proveedor);
    }

    @Override
    public boolean existsById(Integer id) {
        return proveedores.stream()
                .anyMatch(p -> p.getProveedoresId().equals(id));
    }

    @Override
    public long count() {
        return proveedores.size();
    }

    @Override
    public void deleteAll() {
        proveedores.clear();
        nextId = 1;
    }

    /**
     * Busca proveedores por nombre (búsqueda parcial)
     */
    public List<Proveedor> findByNombreContaining(String nombre) {
        return proveedores.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Busca proveedores activos
     */
    public List<Proveedor> findByActivo(boolean activo) {
        return proveedores.stream()
                .filter(p -> p.isActivo() == activo)
                .collect(Collectors.toList());
    }

    /**
     * Busca un proveedor por email
     */
    public Optional<Proveedor> findByEmail(String email) {
        return proveedores.stream()
                .filter(p -> p.getEmail() != null && p.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    /**
     * Busca proveedores por teléfono
     */
    public List<Proveedor> findByTelefono(String telefono) {
        return proveedores.stream()
                .filter(p -> p.getTelefono().equals(telefono))
                .collect(Collectors.toList());
    }
}
