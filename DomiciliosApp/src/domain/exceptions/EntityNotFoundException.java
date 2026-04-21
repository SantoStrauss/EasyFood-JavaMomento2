package domain.exceptions;

/**
 * Excepción lanzada cuando no se encuentra una entidad
 */
public class EntityNotFoundException extends DomiciliosException {
    
    public EntityNotFoundException(String mensaje) {
        super(mensaje);
    }

    public EntityNotFoundException(String entidad, Object id) {
        super(String.format("%s con ID '%s' no encontrado", entidad, id));
    }
}
