package com.nk.gestion.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utilidad de conexión a MySQL
 * Configura: DB_URL, DB_USER, DB_PASS según tu entorno
 */
public class DBConnection {

    private static final String DB_URL  = "jdbc:mysql://localhost:3306/gestion_nk?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";       // ← cambia aquí
    private static final String DB_PASS = "";           // ← cambia aquí

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver MySQL no encontrado", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }
}
