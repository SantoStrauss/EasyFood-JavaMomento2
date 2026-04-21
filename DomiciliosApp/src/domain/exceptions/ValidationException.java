package domain.exceptions;

/**
 * Excepción lanzada cuando hay errores de validación
 */
public class ValidationException extends DomiciliosException {
    
    public ValidationException(String mensaje) {
        super(mensaje);
    }

    public ValidationException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
