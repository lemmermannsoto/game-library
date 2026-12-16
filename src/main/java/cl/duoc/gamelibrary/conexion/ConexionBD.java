package cl.duoc.gamelibrary.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza los parámetros de conexión JDBC hacia MySQL 8 (gamelibrary).
 */
public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/gamelibrary?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión JDBC: " + e.getMessage());
            }
        }
    }
}
