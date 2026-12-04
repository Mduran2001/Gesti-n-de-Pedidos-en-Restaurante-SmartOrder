/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Sockets.ClienteSocket;
import java.io.IOException;
import java.util.Objects;

/**
 *
 * @author mario
 */
public class LoginController {

    private final ClienteSocket cliente;

    public LoginController(ClienteSocket cliente) {

        this.cliente = Objects.requireNonNull(cliente);
    }

    public String iniciarSesion(
            String correo,
            String contrasena) throws IOException {

        if (correo == null || correo.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar el correo.");
        }

        if (contrasena == null
                || contrasena.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar la contraseña.");
        }

        return cliente.iniciarSesion(
                correo.trim(), contrasena);
    }

    public String consultarSesion()
            throws IOException {

        return cliente.consultarSesion();
    }

    public String cerrarSesion()
            throws IOException {

        return cliente.cerrarSesion();
    }
}
