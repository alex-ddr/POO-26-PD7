package bd;

import datos.Editorial;
import datos.EstadoStand;
import datos.Reserva;
import datos.Stand;
import excepciones.ConexionException;
import excepciones.ReservaNoEncontradaException;
import excepciones.StandOcupadoException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO {

    public int insertar(Reserva reserva) {
        String sqlEstado = "SELECT estado FROM stands WHERE id = ?";
        String sqlInsert = "INSERT INTO reservaciones "
                         + "(stand_id, editorial_id, fecha_reserva, costo_total_acordado, "
                         + "monto_pagado, descuento_pronto_pago) "
                         + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        String sqlActualizarStand = "UPDATE stands SET estado = 'RESERVADO'::estado_stand WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);

            try (PreparedStatement chk = conn.prepareStatement(sqlEstado)) {
                chk.setInt(1, reserva.getStand().getId());
                ResultSet rs = chk.executeQuery();
                if (rs.next()) {
                    String estado = rs.getString("estado");
                    if (!"DISPONIBLE".equals(estado)) {
                        conn.rollback();
                        throw new StandOcupadoException(reserva.getStand().getId(), estado);
                    }
                }
            }

            int idGenerado;
            try (PreparedStatement ins = conn.prepareStatement(sqlInsert)) {
                ins.setInt(1, reserva.getStand().getId());
                ins.setInt(2, reserva.getEditorial().getId());
                ins.setDate(3, Date.valueOf(reserva.getFechaReserva()));
                ins.setDouble(4, reserva.getCostoTotalAcordado());
                ins.setDouble(5, reserva.getMontoPagado());
                ins.setBoolean(6, reserva.isDescuentoProntoPagoAplicado());

                ResultSet rs = ins.executeQuery();
                if (!rs.next()) throw new ConexionException("INSERT en reservaciones no devolvió ID.");
                idGenerado = rs.getInt(1);
            }

            try (PreparedStatement upd = conn.prepareStatement(sqlActualizarStand)) {
                upd.setInt(1, reserva.getStand().getId());
                upd.executeUpdate();
            }

            conn.commit();
            return idGenerado;

        } catch (SQLException e) {
            throw new ConexionException("Error al insertar reserva: " + e.getMessage(), e);
        }
    }

    public List<Reserva> leerTodas() {
        List<Reserva> lista = new ArrayList<>();
        String sql = "SELECT r.id, r.fecha_reserva, r.costo_total_acordado, r.monto_pagado, "
                   + "r.descuento_pronto_pago, "
                   + "s.id AS s_id, s.nombre AS s_nombre, s.metros_cuadrados, "
                   + "s.precio_metro_cuadrado, s.estado, "
                   + "e.id AS e_id, e.nombre AS e_nombre, e.correo_contacto "
                   + "FROM reservaciones r "
                   + "INNER JOIN stands s ON r.stand_id = s.id "
                   + "INNER JOIN editoriales e ON r.editorial_id = e.id "
                   + "ORDER BY r.id";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) {
            throw new ConexionException("Error leyendo reservaciones: " + e.getMessage(), e);
        }
        return lista;
    }

    public Reserva buscarPorId(int id) {
        String sql = "SELECT r.id, r.fecha_reserva, r.costo_total_acordado, r.monto_pagado, "
                   + "r.descuento_pronto_pago, "
                   + "s.id AS s_id, s.nombre AS s_nombre, s.metros_cuadrados, "
                   + "s.precio_metro_cuadrado, s.estado, "
                   + "e.id AS e_id, e.nombre AS e_nombre, e.correo_contacto "
                   + "FROM reservaciones r "
                   + "INNER JOIN stands s ON r.stand_id = s.id "
                   + "INNER JOIN editoriales e ON r.editorial_id = e.id "
                   + "WHERE r.id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapear(rs);

        } catch (SQLException e) {
            throw new ConexionException("Error buscando reserva ID " + id + ": " + e.getMessage(), e);
        }
        throw new ReservaNoEncontradaException(id);
    }

    public void actualizar(Reserva reserva) {
        String sql = "UPDATE reservaciones SET costo_total_acordado = ?, "
                   + "monto_pagado = ?, descuento_pronto_pago = ? WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, reserva.getCostoTotalAcordado());
            stmt.setDouble(2, reserva.getMontoPagado());
            stmt.setBoolean(3, reserva.isDescuentoProntoPagoAplicado());
            stmt.setInt(4, reserva.getId());

            int filas = stmt.executeUpdate();
            if (filas == 0) throw new ReservaNoEncontradaException(reserva.getId());

        } catch (SQLException e) {
            throw new ConexionException("Error actualizando reserva: " + e.getMessage(), e);
        }
    }

    public void eliminar(int id) {
        String sqlGetStand  = "SELECT stand_id FROM reservaciones WHERE id = ?";
        String sqlDelReserva = "DELETE FROM reservaciones WHERE id = ?";
        String sqlLiberar   = "UPDATE stands SET estado = 'DISPONIBLE'::estado_stand WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);

            int standId;
            try (PreparedStatement chk = conn.prepareStatement(sqlGetStand)) {
                chk.setInt(1, id);
                ResultSet rs = chk.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    throw new ReservaNoEncontradaException(id);
                }
                standId = rs.getInt("stand_id");
            }

            try (PreparedStatement del = conn.prepareStatement(sqlDelReserva)) {
                del.setInt(1, id);
                del.executeUpdate();
            }

            try (PreparedStatement lib = conn.prepareStatement(sqlLiberar)) {
                lib.setInt(1, standId);
                lib.executeUpdate();
            }

            conn.commit();

        } catch (SQLException e) {
            throw new ConexionException("Error eliminando reserva ID " + id + ": " + e.getMessage(), e);
        }
    }

    private Reserva mapear(ResultSet rs) throws SQLException {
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
        return new Reserva(
            rs.getInt("id"),
            stand,
            editorial,
            rs.getDate("fecha_reserva").toLocalDate(),
            rs.getDouble("costo_total_acordado"),
            rs.getDouble("monto_pagado"),
            rs.getBoolean("descuento_pronto_pago")
        );
    }
}
