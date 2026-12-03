package excepciones;

public class FileyException extends RuntimeException {

    public FileyException(String mensaje) {
        super(mensaje);
    }

    public FileyException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
