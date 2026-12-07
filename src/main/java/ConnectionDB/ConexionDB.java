/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ConnectionDB;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author mario
 */
public class ConexionDB {

    private static final String URL
            = System.getenv("SMARTORDER_DB_URL");

    private static final String USUARIO
            = System.getenv("SMARTORDER_DB_USER");

    private static final String PASSWORD
            = System.getenv("SMARTORDER_DB_PASSWORD");

    public static Connection conectar() throws SQLException {

        if (URL == null || URL.isBlank()
                || USUARIO == null || USUARIO.isBlank()
                || PASSWORD == null || PASSWORD.isBlank()) {

            throw new SQLException(
                    "Las credenciales de la base de datos "
                    + "no estan configuradas.");
        }

        return DriverManager.getConnection(
                URL,
                USUARIO,
                PASSWORD
        );
    }
}
