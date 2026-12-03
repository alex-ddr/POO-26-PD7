package datos;

import java.time.LocalDate;

public class Pago {
    private int id;
    private Reserva reserva;
    private double monto;
    private LocalDate fechaPago;
    private String concepto;

    public Pago(int id, Reserva reserva, double monto, LocalDate fechaPago, String concepto) {
        this.id       = id;
        this.reserva  = reserva;
        this.monto    = monto;
        this.fechaPago = fechaPago;
        this.concepto = concepto;
    }

    public int getId()           { return id; }
    public Reserva getReserva()  { return reserva; }
    public double getMonto()     { return monto; }
    public LocalDate getFechaPago() { return fechaPago; }
    public String getConcepto()  { return concepto; }

    @Override
    public String toString() {
        return String.format(
            "Pago #%d | Reserva #%d (Editorial: %s) | Monto: $%.2f | Fecha: %s | Concepto: %s",
            id, reserva.getId(), reserva.getEditorial().getNombre(),
            monto, fechaPago, concepto
        );
    }
}
