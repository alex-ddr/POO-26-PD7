package datos;

public class SaldoEditorial {
    private final Editorial editorial;
    private final int cantidadReservaciones;
    private final double pagoTotal;
    private final double pagosParciales;
    private final double saldo;

    public SaldoEditorial(Editorial editorial, int cantidadReservaciones,
                          double pagoTotal, double pagosParciales) {
        this.editorial = editorial;
        this.cantidadReservaciones = cantidadReservaciones;
        this.pagoTotal = pagoTotal;
        this.pagosParciales = pagosParciales;
        double diferencia = pagoTotal - pagosParciales;
        this.saldo = Math.abs(diferencia) <= 1e-9 ? 0.0 : diferencia;
    }

    public Editorial getEditorial() { return editorial; }
    public int getCantidadReservaciones() { return cantidadReservaciones; }
    public double getPagoTotal() { return pagoTotal; }
    public double getPagosParciales() { return pagosParciales; }
    public double getSaldo() { return saldo; }
    public boolean isCompletado() { return cantidadReservaciones > 0 && saldo <= 1e-9; }

    @Override
    public String toString() {
        String estado = cantidadReservaciones == 0
                ? "Sin reservaciones"
                : (isCompletado() ? "COMPLETADO" : "PENDIENTE");
        return String.format(
            "Editorial ID: %d | %s | Reservas: %d | Pago Total: $%.2f | Pagos Parciales: $%.2f | Saldo: $%.2f [%s]",
            editorial.getId(), editorial.getNombre(), cantidadReservaciones,
            pagoTotal, pagosParciales, saldo, estado
        );
    }
}
