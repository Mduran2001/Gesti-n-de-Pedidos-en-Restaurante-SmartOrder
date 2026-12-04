/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Server;

import ClientHandler.ClienteHandler;
import Sockets.GestorConexiones;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

/**
 *
 * @author mario
 */
public class Server {

    public static final int PUERTO = 5000;
    public static final int MAX_CLIENTES = 10;

    private final GestorConexiones gestor
            = new GestorConexiones();

    private final ExecutorService trabajadores
            = Executors.newFixedThreadPool(MAX_CLIENTES);

    private volatile boolean activo;
    private volatile ServerSocket servidor;

    public void iniciar() throws IOException {

        String host = System.getProperty(
                "smartorder.host", "127.0.0.1");

        try (ServerSocket socketServidor
                = new ServerSocket()) {

            servidor = socketServidor;

            socketServidor.setReuseAddress(true);

            socketServidor.bind(
                    new InetSocketAddress(
                            InetAddress.getByName(host),
                            PUERTO),
                    MAX_CLIENTES);

            activo = true;

            System.out.println(
                    "---");

            System.out.println(
                    "Servidor SmartOrder iniciado");

            System.out.println(
                    "Direccion: " + host);

            System.out.println(
                    "Puerto: " + PUERTO);

            System.out.println(
                    "Maximo de clientes: " + MAX_CLIENTES);

            System.out.println(
                    "Esperando conexiones...");

            System.out.println(
                    "---");

            while (activo) {

                Socket cliente;

                try {

                    cliente = socketServidor.accept();

                } catch (IOException e) {

                    if (!activo) {
                        break;
                    }

                    throw e;
                }

                if (gestor.cantidadConectados()
                        >= MAX_CLIENTES) {

                    System.out.println(
                            "Limite de clientes alcanzado.");

                    cerrarSocket(cliente);

                    continue;
                }

                gestor.registrar(cliente);

                try {

                    trabajadores.execute(
                            new ClienteHandler(
                                    cliente, gestor));

                    System.out.println(
                            "Cliente conectado: "
                            + cliente.getRemoteSocketAddress());

                    System.out.println(
                            "Clientes activos: "
                            + gestor.cantidadConectados());

                } catch (RejectedExecutionException e) {

                    gestor.retirar(cliente);

                    cerrarSocket(cliente);
                }
            }

        } finally {

            detener();
        }
    }

    public synchronized void detener() {

        activo = false;

        if (servidor != null
                && !servidor.isClosed()) {

            try {

                servidor.close();

            } catch (IOException e) {

                System.err.println(
                        "Error al cerrar servidor: "
                        + e.getMessage());
            }
        }

        gestor.cerrarTodas();

        trabajadores.shutdownNow();
    }

    private void cerrarSocket(Socket socket) {

        try {

            socket.close();

        } catch (IOException e) {

            System.err.println(
                    "Error al cerrar cliente: "
                    + e.getMessage());
        }
    }

    public static void main(String[] args) {

        Server servidor = new Server();

        Runtime.getRuntime().addShutdownHook(
                new Thread(servidor::detener));

        try {

            servidor.iniciar();

        } catch (IOException e) {

            System.err.println(
                    "No se pudo iniciar el servidor: "
                    + e.getMessage());
        }
    }
}
