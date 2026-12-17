package cl.duoc.cineverde.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestiona la conexión con la base de datos H2 en modo MySQL.
 */
public final class ConexionBD {

    private static final String URL = "jdbc:h2:./datos/cineverde;MODE=MySQL;"
            + "INIT=RUNSCRIPT FROM './cineverde.sql'";
    private static final String USUARIO = "sa";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                // sin acción
            }
        }
    }
}
