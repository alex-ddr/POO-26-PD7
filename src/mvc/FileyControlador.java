package mvc;

import datos.Editorial;
import datos.EstadoStand;
import datos.Pago;
import datos.Reserva;
import datos.SaldoEditorial;
import datos.Stand;
import excepciones.FileyException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public class FileyControlador {

    private final FileyModelo modelo;
    private final FileyVista  vista;

    public FileyControlador(FileyModelo modelo, FileyVista vista) {
        this.modelo = modelo;
        this.vista  = vista;
    }

    public void ejecutarDemoCompleto() {
        vista.mostrarSeccion("PRUEBA DE CONEXION A LA BASE DE DATOS");
        boolean conectado = modelo.verificarConexionBD();
        vista.mostrarEstadoConexion(conectado);
        if (!conectado) return;

        demoCRUDStands();
        demoCRUDEditoriales();
        demoCRUDReservas();
        demoCRUDPagos();
        demoListadosPD7();
    }

    private void demoCRUDStands() {
        vista.mostrarSeccion("CRUD: STANDS");

        List<Stand> antes = modelo.obtenerStands();
        vista.mostrarListaStands(antes);

        Stand nuevo = new Stand(0, "Stand Demo PD6", 20.0, 150.0, EstadoStand.DISPONIBLE);
        int idCreado = -1;
        try {
            idCreado = modelo.crearStand(nuevo);
            vista.mostrarMensaje("CREATE -> Stand insertado con ID: " + idCreado);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
            return;
        }

        try {
            Stand encontrado = modelo.obtenerStandPorId(idCreado);
            vista.mostrarStand(encontrado, "READ por ID=" + idCreado);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        Stand actualizado = new Stand(idCreado, "Stand Demo PD6 - ACTUALIZADO", 25.0, 180.0, EstadoStand.DISPONIBLE);
        try {
            modelo.actualizarStand(actualizado);
            vista.mostrarStand(modelo.obtenerStandPorId(idCreado), "UPDATE verificado");
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        try {
            modelo.eliminarStand(idCreado);
            vista.mostrarMensaje("DELETE -> Stand ID " + idCreado + " eliminado correctamente.");
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        vista.mostrarMensaje("Demo excepcion StandNoEncontradoException (ID=99999):");
        try {
            modelo.obtenerStandPorId(99999);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }
    }

    private void demoCRUDEditoriales() {
        vista.mostrarSeccion("CRUD: EDITORIALES");

        List<Editorial> antes = modelo.obtenerEditoriales();
        vista.mostrarListaEditoriales(antes);

        Editorial nueva = new Editorial(0, "Editorial Demo PD6", "demo@pd6.com");
        int idCreado = -1;
        try {
            idCreado = modelo.crearEditorial(nueva);
            vista.mostrarMensaje("CREATE -> Editorial insertada con ID: " + idCreado);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
            return;
        }

        try {
            Editorial encontrada = modelo.obtenerEditorialPorId(idCreado);
            vista.mostrarEditorial(encontrada, "READ por ID=" + idCreado);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        Editorial actualizada = new Editorial(idCreado, "Editorial Demo PD6 - ACTUALIZADA", "nuevo@pd6.com");
        try {
            modelo.actualizarEditorial(actualizada);
            vista.mostrarEditorial(modelo.obtenerEditorialPorId(idCreado), "UPDATE verificado");
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        try {
            modelo.eliminarEditorial(idCreado);
            vista.mostrarMensaje("DELETE -> Editorial ID " + idCreado + " eliminada correctamente.");
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        vista.mostrarMensaje("Demo excepcion EditorialNoEncontradaException (ID=99999):");
        try {
            modelo.obtenerEditorialPorId(99999);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }
    }

    private void demoCRUDReservas() {
        vista.mostrarSeccion("CRUD: RESERVACIONES");

        List<Reserva> antes = modelo.obtenerReservaciones();
        vista.mostrarListaReservaciones(antes);

        List<Stand>     stands     = modelo.obtenerStands();
        List<Editorial> editoriales = modelo.obtenerEditoriales();

        if (stands.isEmpty() || editoriales.isEmpty()) {
            vista.mostrarMensaje("No hay stands o editoriales existentes para demo de Reserva. Saltando CREATE/UPDATE/DELETE.");
            return;
        }

        Stand standDisponible = null;
        for (Stand s : stands) {
            if (s.getEstado() == EstadoStand.DISPONIBLE) { standDisponible = s; break; }
        }

        if (standDisponible == null) {
            vista.mostrarMensaje("No hay stands DISPONIBLES. Demo de Reserva omitida.");
        } else {
            Editorial editorial = editoriales.get(0);
            Reserva nuevaReserva = new Reserva(0, standDisponible, editorial,
                    LocalDate.now(), 3000.0, 0.0, false);

            int idCreado = -1;
            try {
                idCreado = modelo.crearReserva(nuevaReserva);
                vista.mostrarMensaje("CREATE -> Reserva insertada con ID: " + idCreado
                        + " (Stand #" + standDisponible.getId() + " ahora RESERVADO)");
            } catch (FileyException ex) {
                vista.mostrarError(ex.getMessage());
            }

            if (idCreado > 0) {
                try {
                    Reserva encontrada = modelo.obtenerReservaPorId(idCreado);
                    vista.mostrarReserva(encontrada, "READ por ID=" + idCreado);
                } catch (FileyException ex) {
                    vista.mostrarError(ex.getMessage());
                }

                try {
                    Reserva actual    = modelo.obtenerReservaPorId(idCreado);
                    Reserva modificada = new Reserva(idCreado, actual.getStand(), actual.getEditorial(),
                            actual.getFechaReserva(), 3200.0, actual.getMontoPagado(), true);
                    modelo.actualizarReserva(modificada);
                    vista.mostrarReserva(modelo.obtenerReservaPorId(idCreado), "UPDATE verificado");
                } catch (FileyException ex) {
                    vista.mostrarError(ex.getMessage());
                }

                try {
                    modelo.eliminarReserva(idCreado);
                    vista.mostrarMensaje("DELETE -> Reserva ID " + idCreado
                            + " eliminada. Stand #" + standDisponible.getId() + " liberado a DISPONIBLE.");
                } catch (FileyException ex) {
                    vista.mostrarError(ex.getMessage());
                }
            }
        }

        Stand standNoDisponible = null;
        for (Stand s : modelo.obtenerStands()) {
            if (s.getEstado() != EstadoStand.DISPONIBLE) { standNoDisponible = s; break; }
        }
        if (standNoDisponible != null && !editoriales.isEmpty()) {
            vista.mostrarMensaje("Demo excepcion StandOcupadoException (stand ID="
                    + standNoDisponible.getId() + " estado=" + standNoDisponible.getEstado() + "):");
            try {
                Reserva invalida = new Reserva(0, standNoDisponible, editoriales.get(0),
                        LocalDate.now(), 1000.0, 0.0, false);
                modelo.crearReserva(invalida);
            } catch (FileyException ex) {
                vista.mostrarError(ex.getMessage());
            }
        }

        vista.mostrarMensaje("Demo excepcion ReservaNoEncontradaException (ID=99999):");
        try {
            modelo.obtenerReservaPorId(99999);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        System.out.println();
    }

    private void demoCRUDPagos() {
        vista.mostrarSeccion("CRUD: PAGOS (PD6)");

        List<Pago> pagosExistentes = modelo.obtenerPagos();
        vista.mostrarListaPagos(pagosExistentes, "PAGOS (READ: leerTodos)");

        List<Reserva> reservaciones = modelo.obtenerReservaciones();
        if (reservaciones.isEmpty()) {
            vista.mostrarMensaje("No hay reservaciones en BD. Creando una de prueba para demo de PAGOS...");
            reservaciones = crearReservaTemporalParaPagos();
            if (reservaciones == null || reservaciones.isEmpty()) {
                vista.mostrarMensaje("No fue posible crear reservacion temporal. Demo de PAGOS omitida.");
                return;
            }
        }

        Reserva reserva = reservaciones.get(0);
        vista.mostrarMensaje("Usando Reserva #" + reserva.getId()
                + " (Editorial: " + reserva.getEditorial().getNombre()
                + ", Costo: $" + reserva.getCostoTotalAcordado()
                + ", Ya pagado: $" + reserva.getMontoPagado() + ")");

        int idPago1 = -1;
        Pago pago1 = new Pago(0, reserva, 500.0, LocalDate.now(), "Primer abono PD6");
        try {
            idPago1 = modelo.registrarPago(pago1);
            vista.mostrarMensaje("CREATE -> Pago #1 registrado con ID: " + idPago1 + " ($500.00)");
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        int idPago2 = -1;
        Pago pago2 = new Pago(0, reserva, 300.0, LocalDate.now(), "Segundo abono PD6");
        try {
            idPago2 = modelo.registrarPago(pago2);
            vista.mostrarMensaje("CREATE -> Pago #2 registrado con ID: " + idPago2 + " ($300.00)");
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        if (idPago1 > 0) {
            try {
                Pago encontrado = modelo.obtenerPagoPorId(idPago1);
                vista.mostrarPago(encontrado, "READ por ID=" + idPago1);
            } catch (FileyException ex) {
                vista.mostrarError(ex.getMessage());
            }
        }

        YearMonth mesActual = YearMonth.now();
        List<Pago> pagosMes = modelo.obtenerPagosPorMes(mesActual);
        vista.mostrarListaPagos(pagosMes, "PAGOS del mes " + mesActual);
        vista.mostrarResumenPagosMes(pagosMes, mesActual);

        int idEditorial = reserva.getEditorial().getId();
        List<Pago> pagosEditorial = modelo.obtenerPagosPorEditorial(idEditorial);
        vista.mostrarListaPagos(pagosEditorial,
                "PAGOS de Editorial #" + idEditorial + " (" + reserva.getEditorial().getNombre() + ")");

        List<Pago> pagosReserva = modelo.obtenerPagosPorReservacion(reserva.getId());
        vista.mostrarListaPagos(pagosReserva, "PAGOS de Reservacion #" + reserva.getId());

        if (idPago1 > 0) {
            try {
                Pago actualizado = new Pago(idPago1, reserva, 500.0, LocalDate.now(),
                        "Primer abono PD6 - CONCEPTO ACTUALIZADO");
                modelo.actualizarPago(actualizado);
                vista.mostrarPago(modelo.obtenerPagoPorId(idPago1), "UPDATE concepto verificado");
            } catch (FileyException ex) {
                vista.mostrarError(ex.getMessage());
            }
        }

        vista.mostrarMensaje("Demo excepcion PagoExcedeLimiteException (monto=$999999):");
        try {
            Reserva frescoReserva = modelo.obtenerReservaPorId(reserva.getId());
            Pago invalido = new Pago(0, frescoReserva, 999999.0, LocalDate.now(), "Pago invalido");
            modelo.registrarPago(invalido);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        vista.mostrarMensaje("Demo excepcion PagoNoEncontradoException (ID=99999):");
        try {
            modelo.obtenerPagoPorId(99999);
        } catch (FileyException ex) {
            vista.mostrarError(ex.getMessage());
        }

        if (idPago1 > 0) {
            try {
                modelo.eliminarPago(idPago1);
                vista.mostrarMensaje("DELETE -> Pago ID " + idPago1 + " eliminado correctamente.");
            } catch (FileyException ex) {
                vista.mostrarError(ex.getMessage());
            }
        }
        if (idPago2 > 0) {
            try {
                modelo.eliminarPago(idPago2);
                vista.mostrarMensaje("DELETE -> Pago ID " + idPago2 + " eliminado correctamente.");
            } catch (FileyException ex) {
                vista.mostrarError(ex.getMessage());
            }
        }

        System.out.println();
    }

    private void demoListadosPD7() {
        vista.mostrarSeccion("LISTADOS DE EDITORIALES Y SALDOS (PD7)");

        List<Editorial> completadas = modelo.obtenerEditorialesCompletadas();
        vista.mostrarListaEditorialesCompletadas(completadas);

        List<SaldoEditorial> saldos = modelo.obtenerSaldosEditoriales();
        vista.mostrarListaSaldosEditoriales(saldos);

        if (completadas.isEmpty()) {
            Reserva reservaPendiente = null;
            for (Reserva r : modelo.obtenerReservaciones()) {
                if (r.getCostoTotalAcordado() - r.getMontoPagado() > 1e-9) {
                    reservaPendiente = r;
                    break;
                }
            }

            if (reservaPendiente != null) {
                double restante = reservaPendiente.getCostoTotalAcordado() - reservaPendiente.getMontoPagado();
                vista.mostrarMensaje(String.format(
                    "Simulando liquidacion de Reserva #%d (%s) con abono de $%.2f...",
                    reservaPendiente.getId(), reservaPendiente.getEditorial().getNombre(), restante
                ));

                int idPagoLiquidacion = -1;
                try {
                    Pago liquidacion = new Pago(0, reservaPendiente, restante, LocalDate.now(), "Liquidacion demo PD7");
                    idPagoLiquidacion = modelo.registrarPago(liquidacion);

                    vista.mostrarListaEditorialesCompletadas(modelo.obtenerEditorialesCompletadas());
                    vista.mostrarListaSaldosEditoriales(modelo.obtenerSaldosEditoriales());
                } catch (FileyException ex) {
                    vista.mostrarError(ex.getMessage());
                } finally {
                    if (idPagoLiquidacion > 0) {
                        try {
                            modelo.eliminarPago(idPagoLiquidacion);
                            vista.mostrarMensaje("Pago temporal de liquidacion ID " + idPagoLiquidacion + " revertido para mantener BD limpia.");
                        } catch (FileyException ex) {
                            vista.mostrarError(ex.getMessage());
                        }
                    }
                }
            }
        }
    }

    private List<Reserva> crearReservaTemporalParaPagos() {
        List<Stand>     stands      = modelo.obtenerStands();
        List<Editorial> editoriales = modelo.obtenerEditoriales();
        if (stands.isEmpty() || editoriales.isEmpty()) return null;

        Stand standDisponible = null;
        for (Stand s : stands) {
            if (s.getEstado() == EstadoStand.DISPONIBLE) { standDisponible = s; break; }
        }
        if (standDisponible == null) return null;

        try {
            Reserva r = new Reserva(0, standDisponible, editoriales.get(0),
                    LocalDate.now(), 5000.0, 0.0, false);
            modelo.crearReserva(r);
            return modelo.obtenerReservaciones();
        } catch (FileyException ex) {
            vista.mostrarError("No se pudo crear reservación temporal: " + ex.getMessage());
            return null;
        }
    }

    public void iniciarLecturaYPresentacion() {
        ejecutarDemoCompleto();
    }
}
