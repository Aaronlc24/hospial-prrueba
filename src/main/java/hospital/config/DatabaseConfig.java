/*
Autor: Aaron Lopez
Fecha: 06-12-2025
Version: 1.0
Descripción: clase que maneja la configuración de la base de datos
*/


package hospital.config;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {

    private static final String URL =
            "jdbc:mysql://localhost:3307/hospitaldb?useSSL=false&serverTimezone=UTC";
    private static final String USER = "hospitaluser";
    private static final String PASSWORD = "hospital123";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
