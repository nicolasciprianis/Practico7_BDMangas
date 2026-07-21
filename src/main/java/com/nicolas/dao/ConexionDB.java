package com.nicolas.dao;

import java.sql.*;

public class ConexionDB {

    private static final String URL    = "jdbc:mysql://localhost:3306/manga_db?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CLAVE   = "root";

    private static Connection conexion;

    public static Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
        }
        return conexion;
    }
}