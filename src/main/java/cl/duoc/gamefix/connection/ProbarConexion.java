package cl.duoc.gamefix.connection;

import java.sql.Connection;
import java.sql.SQLException;
// Probar conexion a MySQL.
public class ProbarConexion {

    public static void main(String[] args) {
        try (Connection con = ConexionBD.getConnection()) {
            System.out.println("Conexión exitosa a MySQL (gamefix).");
        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}