package ua.edu.nuos.paral_lab5.server.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLConnector {
    private static final String url = "jdbc:mysql://localhost:3306/weather_db";
    private static final String user = "julia";
    private static final String password = "1234";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}