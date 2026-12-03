package excepciones;

public class StandNoEncontradoException extends FileyException {

    private final int idStand;

    public StandNoEncontradoException(int idStand) {
        super("[STAND] No se encontró el stand con ID: " + idStand);
        this.idStand = idStand;
    }

    public int getIdStand() {
        return idStand;
    }
}
