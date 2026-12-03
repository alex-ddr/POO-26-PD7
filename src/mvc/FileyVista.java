package mvc;

import datos.Editorial;
import datos.Pago;
import datos.Reserva;
import datos.Stand;

import java.time.YearMonth;
import java.util.List;

public class FileyVista {

    public void mostrarEstadoConexion(boolean exito) {
        System.out.println("==================================================");
        if (exito) {
            System.out.println(" [CONEXION EXITOSA] Conectado a la BD en la nube (JDBC/PostgreSQL - Neon).");
        } else {
            System.out.println(" [ERROR DE CONEXION] No se pudo conectar a la Base de Datos.");
        }
        System.out.println("==================================================\n");
    }

    public void mostrarListaStands(List<Stand> stands) {
        System.out.println("--- STANDS (READ: leerTodos) ---");
        if (stands.isEmpty()) System.out.println("  (sin registros)");
        for (Stand s : stands) System.out.println("  * " + s);
        System.out.println();
    }

    public void mostrarStand(Stand s, String etiqueta) {
        System.out.println("  [" + etiqueta + "] " + s);
    }

    public void mostrarListaEditoriales(List<Editorial> editoriales) {
        System.out.println("--- EDITORIALES (READ: leerTodas) ---");
        if (editoriales.isEmpty()) System.out.println("  (sin registros)");
        for (Editorial e : editoriales) System.out.println("  * " + e);
        System.out.println();
    }

    public void mostrarEditorial(Editorial e, String etiqueta) {
        System.out.println("  [" + etiqueta + "] " + e);
    }

    public void mostrarListaReservaciones(List<Reserva> reservaciones) {
        System.out.println("--- RESERVACIONES (READ: leerTodas con INNER JOIN) ---");
        if (reservaciones.isEmpty()) System.out.println("  (sin registros)");
        for (Reserva r : reservaciones) System.out.println("  * " + r);
        System.out.println();
    }

    public void mostrarReserva(Reserva r, String etiqueta) {
        System.out.println("  [" + etiqueta + "] " + r);
    }

    public void mostrarListaPagos(List<Pago> pagos, String titulo) {
        System.out.println("--- " + titulo + " ---");
        if (pagos.isEmpty()) System.out.println("  (sin registros)");
        for (Pago p : pagos) System.out.println("  * " + p);
        System.out.println();
    }

    public void mostrarPago(Pago p, String etiqueta) {
        System.out.println("  [" + etiqueta + "] " + p);
    }

    public void mostrarResumenPagosMes(List<Pago> pagos, YearMonth ym) {
        double total = pagos.stream().mapToDouble(Pago::getMonto).sum();
        System.out.printf("  >> Total pagado en %s: $%.2f (%d pagos)%n", ym, total, pagos.size());
    }

    public void mostrarSeccion(String titulo) {
        System.out.println("\n========== " + titulo + " ==========");
    }

    public void mostrarMensaje(String msg) {
        System.out.println("  >> " + msg);
    }

    public void mostrarError(String msg) {
        System.out.println("  [!] EXCEPCION CAPTURADA: " + msg);
    }
}
