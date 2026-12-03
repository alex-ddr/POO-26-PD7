package bd;

import excepciones.ConexionException;

import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {

    public static Connection obtenerConexion() {
        try (FileInputStream fis = new FileInputStream(".env")) {
            Properties props = new Properties();
            props.load(fis);

            String connString = props.getProperty("DATABASE_URL").replace("\"", "").trim();
            return DriverManager.getConnection(connString);

        } catch (Exception e) {
            throw new ConexionException("Error leyendo .env o conectando a Neon: " + e.getMessage(), e);
        }
    }

    public static boolean probarConexion() {
        try (Connection conn = obtenerConexion()) {
            return conn != null && !conn.isClosed();
        } catch (ConexionException | SQLException e) {
            System.err.println("Error de conexión: " + e.getMessage());
            return false;
        }
    }
}
