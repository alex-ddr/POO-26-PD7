package excepciones;

public class EditorialNoEncontradaException extends FileyException {

    private final int idEditorial;

    public EditorialNoEncontradaException(int idEditorial) {
        super("[EDITORIAL] No se encontró la editorial con ID: " + idEditorial);
        this.idEditorial = idEditorial;
    }

    public int getIdEditorial() {
        return idEditorial;
    }
}
