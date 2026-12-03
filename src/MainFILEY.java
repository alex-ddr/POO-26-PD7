import bd.EditorialDAO;
import bd.PagoDAO;
import bd.ReservaDAO;
import bd.StandDAO;
import mvc.FileyControlador;
import mvc.FileyModelo;
import mvc.FileyVista;

public class MainFILEY {
    public static void main(String[] args) {
        StandDAO     standDAO     = new StandDAO();
        EditorialDAO editorialDAO = new EditorialDAO();
        ReservaDAO   reservaDAO   = new ReservaDAO();
        PagoDAO      pagoDAO      = new PagoDAO();

        FileyModelo      modelo      = new FileyModelo(standDAO, editorialDAO, reservaDAO, pagoDAO);
        FileyVista       vista       = new FileyVista();
        FileyControlador controlador = new FileyControlador(modelo, vista);

        controlador.ejecutarDemoCompleto();
    }
}
