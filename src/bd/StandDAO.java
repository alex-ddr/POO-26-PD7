package bd;

import datos.EstadoStand;
import datos.Stand;
import excepciones.ConexionException;
import excepciones.StandNoEncontradoException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StandDAO {

    public int insertar(Stand stand) {
        String sql = "INSERT INTO stands (nombre, metros_cuadrados, precio_metro_cuadrado, estado) "
                   + "VALUES (?, ?, ?, ?::estado_stand) RETURNING id";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, stand.getNombre());
            stmt.setDouble(2, stand.getMetrosCuadrados());
            stmt.setDouble(3, stand.getPrecioPorMetroCuadrado());
            stmt.setString(4, stand.getEstado().name());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
            throw new ConexionException("INSERT en stands no devolvió ID generado.");

        } catch (SQLException e) {
            throw new ConexionException("Error al insertar stand: " + e.getMessage(), e);
        }
    }

    public List<Stand> leerTodos() {
        List<Stand> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, metros_cuadrados, precio_metro_cuadrado, estado "
                   + "FROM stands ORDER BY id";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) {
            throw new ConexionException("Error leyendo stands: " + e.getMessage(), e);
        }
        return lista;
    }

    public Stand buscarPorId(int id) {
        String sql = "SELECT id, nombre, metros_cuadrados, precio_metro_cuadrado, estado "
                   + "FROM stands WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapear(rs);

        } catch (SQLException e) {
            throw new ConexionException("Error buscando stand ID " + id + ": " + e.getMessage(), e);
        }
        throw new StandNoEncontradoException(id);
    }

    public void actualizar(Stand stand) {
        String sql = "UPDATE stands SET nombre = ?, metros_cuadrados = ?, "
                   + "precio_metro_cuadrado = ?, estado = ?::estado_stand "
                   + "WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, stand.getNombre());
            stmt.setDouble(2, stand.getMetrosCuadrados());
            stmt.setDouble(3, stand.getPrecioPorMetroCuadrado());
            stmt.setString(4, stand.getEstado().name());
            stmt.setInt(5, stand.getId());

            int filas = stmt.executeUpdate();
            if (filas == 0) throw new StandNoEncontradoException(stand.getId());

        } catch (SQLException e) {
            throw new ConexionException("Error actualizando stand: " + e.getMessage(), e);
        }
    }

    public void eliminar(int id) {
        String sql = "DELETE FROM stands WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int filas = stmt.executeUpdate();
            if (filas == 0) throw new StandNoEncontradoException(id);

        } catch (SQLException e) {
            throw new ConexionException("Error eliminando stand ID " + id + ": " + e.getMessage(), e);
        }
    }

    private Stand mapear(ResultSet rs) throws SQLException {
        return new Stand(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getDouble("metros_cuadrados"),
            rs.getDouble("precio_metro_cuadrado"),
            EstadoStand.valueOf(rs.getString("estado"))
        );
    }
}
