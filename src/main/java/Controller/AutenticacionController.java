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
public class AutenticacionController {

    private final ClienteSocket cliente;

    public AutenticacionController(ClienteSocket cliente) {

        this.cliente = Objects.requireNonNull(cliente);
    }

    public String consultarSesion() throws IOException {

        return cliente.consultarSesion();
    }

    public boolean existeSesionActiva() throws IOException {

        String respuesta = cliente.consultarSesion();

        if (respuesta.startsWith("OK")) {

            return true;
        }

        if ("Usuario no autenticado".equals(respuesta)) {

            return false;
        }

        throw new IOException(respuesta);
    }

    public String cerrarSesion() throws IOException {

        return cliente.cerrarSesion();
    }
}
