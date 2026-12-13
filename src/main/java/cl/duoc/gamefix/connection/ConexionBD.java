package cl.duoc.gamefix.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Provee conexiones JDBC hacia la base de datos MySQL de GameFix. */
public final class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/gamefix"
            + "?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "root";
    private static final String CLAVE = "system";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}