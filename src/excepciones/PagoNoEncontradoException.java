package excepciones;

public class PagoNoEncontradoException extends FileyException {

    private final int idPago;

    public PagoNoEncontradoException(int idPago) {
        super("[PAGO] No se encontró el pago con ID: " + idPago);
        this.idPago = idPago;
    }

    public int getIdPago() {
        return idPago;
    }
}
