package com.itpn.scvi.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    // Asegúrate de poner tu IP y credenciales reales aquí
    private static final String URL = "jdbc:sqlserver://192.168.122.56:1433;"
            + "databaseName=SCVI_DB;"
            + "encrypt=true;"
            + "trustServerCertificate=true;";

    // Usa tu usuario de SQL Server (por ejemplo 'sa' o el que uses para conectarte)
    private static final String USER = "sa";
    private static final String PASSWORD = "Hola"; // <-- CAMBIA ESTO

    private static Connection conexion = null;

    private ConexionDB() {}

    public static Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                conexion = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Conexión establecida con la base de datos.");
            }
        } catch (Exception e) {
            System.err.println("❌ Error al conectar: " + e.getMessage());
        }
        return conexion;
    }

    public static void cerrarConexion() {
        if (conexion != null) {
            try {
                conexion.close();
                conexion = null;
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}