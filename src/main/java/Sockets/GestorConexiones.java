/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Sockets;

import java.io.IOException;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 * @author mario
 */
public class GestorConexiones {

    private final Set<Socket> clientes
            = ConcurrentHashMap.newKeySet();

    public boolean registrar(Socket cliente) {

        if (cliente == null || cliente.isClosed()) {

            return false;
        }

        return clientes.add(cliente);
    }

    public void retirar(Socket cliente) {

        if (cliente != null) {

            clientes.remove(cliente);
        }
    }

    public int cantidadConectados() {

        return clientes.size();
    }

    public void cerrarTodas() {

        for (Socket cliente : clientes) {

            try {

                cliente.close();

            } catch (IOException e) {

                System.err.println(
                        "Error al cerrar conexion: "
                        + e.getMessage());

            } finally {

                clientes.remove(cliente);
            }
        }
    }
}
