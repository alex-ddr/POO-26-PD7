package bd;

import datos.Editorial;
import excepciones.ConexionException;
import excepciones.EditorialNoEncontradaException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EditorialDAO {

    public int insertar(Editorial editorial) {
        String sql = "INSERT INTO editoriales (nombre, correo_contacto) VALUES (?, ?) RETURNING id";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, editorial.getNombre());
            stmt.setString(2, editorial.getCorreoContacto());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
            throw new ConexionException("INSERT en editoriales no devolvió ID generado.");

        } catch (SQLException e) {
            throw new ConexionException("Error al insertar editorial: " + e.getMessage(), e);
        }
    }

    public List<Editorial> leerTodas() {
        List<Editorial> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, correo_contacto FROM editoriales ORDER BY id";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) {
            throw new ConexionException("Error leyendo editoriales: " + e.getMessage(), e);
        }
        return lista;
    }

    public Editorial buscarPorId(int id) {
        String sql = "SELECT id, nombre, correo_contacto FROM editoriales WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapear(rs);

        } catch (SQLException e) {
            throw new ConexionException("Error buscando editorial ID " + id + ": " + e.getMessage(), e);
        }
        throw new EditorialNoEncontradaException(id);
    }

    public void actualizar(Editorial editorial) {
        String sql = "UPDATE editoriales SET nombre = ?, correo_contacto = ? WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, editorial.getNombre());
            stmt.setString(2, editorial.getCorreoContacto());
            stmt.setInt(3, editorial.getId());

            int filas = stmt.executeUpdate();
            if (filas == 0) throw new EditorialNoEncontradaException(editorial.getId());

        } catch (SQLException e) {
            throw new ConexionException("Error actualizando editorial: " + e.getMessage(), e);
        }
    }

    public void eliminar(int id) {
        String sql = "DELETE FROM editoriales WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int filas = stmt.executeUpdate();
            if (filas == 0) throw new EditorialNoEncontradaException(id);

        } catch (SQLException e) {
            throw new ConexionException("Error eliminando editorial ID " + id + ": " + e.getMessage(), e);
        }
    }

    private Editorial mapear(ResultSet rs) throws SQLException {
        return new Editorial(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getString("correo_contacto")
        );
    }
}
