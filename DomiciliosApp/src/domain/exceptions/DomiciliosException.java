package domain.exceptions;

/**
 * Excepción base para todas las excepciones del dominio
 */
public class DomiciliosException extends Exception {
    
    public DomiciliosException(String mensaje) {
        super(mensaje);
    }

    public DomiciliosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
