package excepciones;

public class ConexionException extends FileyException {

    public ConexionException(String mensaje) {
        super("[CONEXIÓN] " + mensaje);
    }

    public ConexionException(String mensaje, Throwable causa) {
        super("[CONEXIÓN] " + mensaje, causa);
    }
}
