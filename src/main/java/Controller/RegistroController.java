/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Sockets.ClienteSocket;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;

/**
 *
 * @author mario
 */
public class RegistroController {

    private final ClienteSocket cliente;

    public RegistroController(ClienteSocket cliente) {

        this.cliente = Objects.requireNonNull(cliente);
    }

    public String registrarUsuario(
            int idRol,
            String nombre,
            String apellido,
            String correo,
            String contrasena) throws IOException {

        if (idRol <= 0) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un rol.");
        }

        if (nombre == null || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar el nombre.");
        }

        if (apellido == null || apellido.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar el apellido.");
        }

        if (correo == null || correo.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar el correo.");
        }

        if (contrasena == null || contrasena.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar la contrasena.");
        }

        String solicitud = "REGISTRAR_USUARIO "
                + idRol + " "
                + codificar(nombre.trim()) + " "
                + codificar(apellido.trim()) + " "
                + codificar(correo.trim()) + " "
                + codificar(contrasena);

        return cliente.enviar(solicitud);
    }

    private String codificar(String valor) {

        return Base64.getEncoder().encodeToString(
                valor.getBytes(StandardCharsets.UTF_8));
    }
}
