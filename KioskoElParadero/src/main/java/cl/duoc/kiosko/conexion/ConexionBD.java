package cl.duoc.kiosko.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Clase que tiene los datos para conectarse a MySQL (XAMPP)
public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/kiosko";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    // abre una conexion a la base de datos
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    // cierra la conexion si esta abierta
    public static void cerrar(Connection conexion) {
        try {
            if (conexion != null) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.out.println("No se pudo cerrar la conexion.");
        }
    }
}
