package domain.exceptions;

/**
 * Excepción lanzada cuando hay errores en operaciones de negocio
 */
public class BusinessException extends DomiciliosException {
    
    public BusinessException(String mensaje) {
        super(mensaje);
    }

    public BusinessException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
