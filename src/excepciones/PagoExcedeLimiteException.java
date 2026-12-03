package excepciones;

public class PagoExcedeLimiteException extends FileyException {

    private final int    idReserva;
    private final double montoPendiente;
    private final double montoIntentado;

    public PagoExcedeLimiteException(int idReserva, double montoPendiente, double montoIntentado) {
        super(String.format(
            "[PAGO] El monto $%.2f excede el saldo pendiente ($%.2f) de la reserva #%d.",
            montoIntentado, montoPendiente, idReserva
        ));
        this.idReserva      = idReserva;
        this.montoPendiente = montoPendiente;
        this.montoIntentado = montoIntentado;
    }

    public int    getIdReserva()      { return idReserva; }
    public double getMontoPendiente() { return montoPendiente; }
    public double getMontoIntentado() { return montoIntentado; }
}
