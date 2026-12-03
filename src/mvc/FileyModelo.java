package mvc;

import bd.ConexionBD;
import bd.EditorialDAO;
import bd.PagoDAO;
import bd.ReservaDAO;
import bd.StandDAO;
import datos.Editorial;
import datos.Pago;
import datos.Reserva;
import datos.SaldoEditorial;
import datos.Stand;

import java.time.YearMonth;
import java.util.List;

public class FileyModelo {

    private final StandDAO     standDAO;
    private final EditorialDAO editorialDAO;
    private final ReservaDAO   reservaDAO;
    private final PagoDAO      pagoDAO;

    public FileyModelo(StandDAO standDAO, EditorialDAO editorialDAO,
                       ReservaDAO reservaDAO, PagoDAO pagoDAO) {
        this.standDAO    = standDAO;
        this.editorialDAO = editorialDAO;
        this.reservaDAO  = reservaDAO;
        this.pagoDAO     = pagoDAO;
    }

    public boolean verificarConexionBD() { return ConexionBD.probarConexion(); }

    public List<Stand> obtenerStands()          { return standDAO.leerTodos(); }
    public Stand obtenerStandPorId(int id)      { return standDAO.buscarPorId(id); }
    public int crearStand(Stand s)              { return standDAO.insertar(s); }
    public void actualizarStand(Stand s)        { standDAO.actualizar(s); }
    public void eliminarStand(int id)           { standDAO.eliminar(id); }

    public List<Editorial> obtenerEditoriales()         { return editorialDAO.leerTodas(); }
    public Editorial obtenerEditorialPorId(int id)      { return editorialDAO.buscarPorId(id); }
    public int crearEditorial(Editorial e)              { return editorialDAO.insertar(e); }
    public void actualizarEditorial(Editorial e)        { editorialDAO.actualizar(e); }
    public void eliminarEditorial(int id)               { editorialDAO.eliminar(id); }
    public List<Editorial> obtenerEditorialesCompletadas() { return editorialDAO.leerCompletadas(); }
    public List<SaldoEditorial> obtenerSaldosEditoriales() { return editorialDAO.leerSaldos(); }

    public List<Reserva> obtenerReservaciones()          { return reservaDAO.leerTodas(); }
    public Reserva obtenerReservaPorId(int id)           { return reservaDAO.buscarPorId(id); }
    public int crearReserva(Reserva r)                   { return reservaDAO.insertar(r); }
    public void actualizarReserva(Reserva r)             { reservaDAO.actualizar(r); }
    public void eliminarReserva(int id)                  { reservaDAO.eliminar(id); }

    public List<Pago> obtenerPagos()                       { return pagoDAO.leerTodos(); }
    public Pago obtenerPagoPorId(int id)                   { return pagoDAO.buscarPorId(id); }
    public int registrarPago(Pago p)                       { return pagoDAO.insertar(p); }
    public void actualizarPago(Pago p)                     { pagoDAO.actualizar(p); }
    public void eliminarPago(int id)                       { pagoDAO.eliminar(id); }
    public List<Pago> obtenerPagosPorMes(YearMonth ym)     { return pagoDAO.leerPorMes(ym); }
    public List<Pago> obtenerPagosPorEditorial(int idEdit) { return pagoDAO.leerPorEditorial(idEdit); }
    public List<Pago> obtenerPagosPorReservacion(int idR)  { return pagoDAO.leerPorReservacion(idR); }
}
