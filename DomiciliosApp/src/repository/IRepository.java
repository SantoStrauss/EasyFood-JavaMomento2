package repository;

import domain.exceptions.EntityNotFoundException;
import domain.exceptions.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz genérica para repositorios
 * Define las operaciones CRUD básicas
 */
public interface IRepository<T, ID> {
    
    /**
     * Guarda una entidad
     */
    T save(T entity) throws ValidationException;
    
    /**
     * Busca una entidad por ID
     */
    Optional<T> findById(ID id);
    
    /**
     * Obtiene todas las entidades
     */
    List<T> findAll();
    
    /**
     * Actualiza una entidad
     */
    T update(T entity) throws ValidationException, EntityNotFoundException;
    
    /**
     * Elimina una entidad por ID
     */
    void deleteById(ID id) throws EntityNotFoundException;
    
    /**
     * Verifica si existe una entidad con el ID dado
     */
    boolean existsById(ID id);
    
    /**
     * Cuenta el total de entidades
     */
    long count();
    
    /**
     * Elimina todas las entidades
     */
    void deleteAll();
}
