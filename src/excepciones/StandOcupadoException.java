package excepciones;

public class StandOcupadoException extends FileyException {

    private final int idStand;
    private final String estadoActual;

    public StandOcupadoException(int idStand, String estadoActual) {
        super("[STAND] El stand ID " + idStand + " no está disponible. Estado actual: " + estadoActual);
        this.idStand = idStand;
        this.estadoActual = estadoActual;
    }

    public int getIdStand() { return idStand; }
    public String getEstadoActual() { return estadoActual; }
}
