package bd;

import datos.Editorial;
import datos.EstadoStand;
import datos.Pago;
import datos.Reserva;
import datos.Stand;
import excepciones.ConexionException;
import excepciones.PagoExcedeLimiteException;
import excepciones.PagoNoEncontradoException;

import java.sql.*;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class PagoDAO {

    public int insertar(Pago pago) {
        String sqlSaldo = "SELECT costo_total_acordado, monto_pagado FROM reservaciones WHERE id = ?";
        String sqlInsert = "INSERT INTO pagos (reservacion_id, monto, fecha_pago, concepto) "
                         + "VALUES (?, ?, ?, ?) RETURNING id";
        String sqlActualizar = "UPDATE reservaciones SET monto_pagado = monto_pagado + ? WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);

            double pendiente;
            try (PreparedStatement chk = conn.prepareStatement(sqlSaldo)) {
                chk.setInt(1, pago.getReserva().getId());
                ResultSet rs = chk.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    throw new ConexionException("Reservación ID " + pago.getReserva().getId() + " no existe.");
                }
                double total  = rs.getDouble("costo_total_acordado");
                double pagado = rs.getDouble("monto_pagado");
                pendiente = total - pagado;
            }

            if (pago.getMonto() > pendiente + 1e-9) {
                conn.rollback();
                throw new PagoExcedeLimiteException(
                    pago.getReserva().getId(), pendiente, pago.getMonto());
            }

            int idGenerado;
            try (PreparedStatement ins = conn.prepareStatement(sqlInsert)) {
                ins.setInt(1, pago.getReserva().getId());
                ins.setDouble(2, pago.getMonto());
                ins.setDate(3, Date.valueOf(pago.getFechaPago()));
                ins.setString(4, pago.getConcepto());
                ResultSet rs = ins.executeQuery();
                if (!rs.next()) throw new ConexionException("INSERT en pagos no devolvió ID.");
                idGenerado = rs.getInt(1);
            }

            try (PreparedStatement upd = conn.prepareStatement(sqlActualizar)) {
                upd.setDouble(1, pago.getMonto());
                upd.setInt(2, pago.getReserva().getId());
                upd.executeUpdate();
            }

            conn.commit();
            return idGenerado;

        } catch (SQLException e) {
            throw new ConexionException("Error al insertar pago: " + e.getMessage(), e);
        }
    }

    public List<Pago> leerTodos() {
        String sql = buildSelectBase() + " ORDER BY p.fecha_pago, p.id";
        return ejecutarConsulta(sql);
    }

    public Pago buscarPorId(int id) {
        String sql = buildSelectBase() + " WHERE p.id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            throw new ConexionException("Error buscando pago ID " + id + ": " + e.getMessage(), e);
        }
        throw new PagoNoEncontradoException(id);
    }

    public List<Pago> leerPorMes(YearMonth ym) {
        String sql = buildSelectBase()
            + " WHERE EXTRACT(YEAR FROM p.fecha_pago)  = ?"
            + "   AND EXTRACT(MONTH FROM p.fecha_pago) = ?"
            + " ORDER BY p.fecha_pago, p.id";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ym.getYear());
            stmt.setInt(2, ym.getMonthValue());
            return mapearLista(stmt.executeQuery());
        } catch (SQLException e) {
            throw new ConexionException("Error leyendo pagos del mes " + ym + ": " + e.getMessage(), e);
        }
    }

    public List<Pago> leerPorEditorial(int idEditorial) {
        String sql = buildSelectBase()
            + " WHERE r.editorial_id = ?"
            + " ORDER BY p.fecha_pago, p.id";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idEditorial);
            return mapearLista(stmt.executeQuery());
        } catch (SQLException e) {
            throw new ConexionException(
                "Error leyendo pagos de editorial ID " + idEditorial + ": " + e.getMessage(), e);
        }
    }

    public List<Pago> leerPorReservacion(int idReservacion) {
        String sql = buildSelectBase()
            + " WHERE p.reservacion_id = ?"
            + " ORDER BY p.fecha_pago, p.id";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idReservacion);
            return mapearLista(stmt.executeQuery());
        } catch (SQLException e) {
            throw new ConexionException(
                "Error leyendo pagos de reservación ID " + idReservacion + ": " + e.getMessage(), e);
        }
    }

    public void actualizar(Pago pago) {
        String sql = "UPDATE pagos SET concepto = ? WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, pago.getConcepto());
            stmt.setInt(2, pago.getId());
            int filas = stmt.executeUpdate();
            if (filas == 0) throw new PagoNoEncontradoException(pago.getId());
        } catch (SQLException e) {
            throw new ConexionException("Error actualizando pago: " + e.getMessage(), e);
        }
    }

    public void eliminar(int id) {
        String sqlGet = "SELECT monto, reservacion_id FROM pagos WHERE id = ?";
        String sqlDel = "DELETE FROM pagos WHERE id = ?";
        String sqlUpd = "UPDATE reservaciones SET monto_pagado = monto_pagado - ? WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);

            double monto;
            int    idReserva;
            try (PreparedStatement chk = conn.prepareStatement(sqlGet)) {
                chk.setInt(1, id);
                ResultSet rs = chk.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    throw new PagoNoEncontradoException(id);
                }
                monto     = rs.getDouble("monto");
                idReserva = rs.getInt("reservacion_id");
            }

            try (PreparedStatement del = conn.prepareStatement(sqlDel)) {
                del.setInt(1, id);
                del.executeUpdate();
            }

            try (PreparedStatement upd = conn.prepareStatement(sqlUpd)) {
                upd.setDouble(1, monto);
                upd.setInt(2, idReserva);
                upd.executeUpdate();
            }

            conn.commit();

        } catch (SQLException e) {
            throw new ConexionException("Error eliminando pago ID " + id + ": " + e.getMessage(), e);
        }
    }

    private String buildSelectBase() {
        return "SELECT p.id, p.monto, p.fecha_pago, p.concepto, "
             + "r.id AS r_id, r.fecha_reserva, r.costo_total_acordado, r.monto_pagado, "
             + "r.descuento_pronto_pago, "
             + "s.id AS s_id, s.nombre AS s_nombre, s.metros_cuadrados, "
             + "s.precio_metro_cuadrado, s.estado, "
             + "e.id AS e_id, e.nombre AS e_nombre, e.correo_contacto "
             + "FROM pagos p "
             + "INNER JOIN reservaciones r ON p.reservacion_id = r.id "
             + "INNER JOIN stands        s ON r.stand_id       = s.id "
             + "INNER JOIN editoriales   e ON r.editorial_id   = e.id";
    }

    private List<Pago> ejecutarConsulta(String sql) {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return mapearLista(rs);
        } catch (SQLException e) {
            throw new ConexionException("Error en consulta de pagos: " + e.getMessage(), e);
        }
    }

    private List<Pago> mapearLista(ResultSet rs) throws SQLException {
        List<Pago> lista = new ArrayList<>();
        while (rs.next()) lista.add(mapear(rs));
        return lista;
    }

    private Pago mapear(ResultSet rs) throws SQLException {
        Stand stand = new Stand(
            rs.getInt("s_id"),
            rs.getString("s_nombre"),
            rs.getDouble("metros_cuadrados"),
            rs.getDouble("precio_metro_cuadrado"),
            EstadoStand.valueOf(rs.getString("estado"))
        );
        Editorial editorial = new Editorial(
            rs.getInt("e_id"),
            rs.getString("e_nombre"),
            rs.getString("correo_contacto")
        );
        Reserva reserva = new Reserva(
            rs.getInt("r_id"),
            stand,
            editorial,
            rs.getDate("fecha_reserva").toLocalDate(),
            rs.getDouble("costo_total_acordado"),
            rs.getDouble("monto_pagado"),
            rs.getBoolean("descuento_pronto_pago")
        );
        return new Pago(
            rs.getInt("id"),
            reserva,
            rs.getDouble("monto"),
            rs.getDate("fecha_pago").toLocalDate(),
            rs.getString("concepto")
        );
    }
}
