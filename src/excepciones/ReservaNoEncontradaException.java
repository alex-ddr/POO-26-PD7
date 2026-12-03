package excepciones;

public class ReservaNoEncontradaException extends FileyException {

    private final int idReserva;

    public ReservaNoEncontradaException(int idReserva) {
        super("[RESERVA] No se encontró la reserva con ID: " + idReserva);
        this.idReserva = idReserva;
    }

    public int getIdReserva() {
        return idReserva;
    }
}
