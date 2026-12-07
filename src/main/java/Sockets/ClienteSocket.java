/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Sockets;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import java.net.InetSocketAddress;
import java.net.Socket;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 *
 * @author mario
 */
public class ClienteSocket implements AutoCloseable {

    public static final String HOST = "127.0.0.1";
    public static final int PUERTO = 5001;

    private static final int MAX_MENSAJE = 1024;

    private final Socket socket;
    private final BufferedReader entrada;
    private final PrintWriter salida;

    public ClienteSocket() throws IOException {

        this(HOST, PUERTO);
    }

    public ClienteSocket(String host, int puerto)
            throws IOException {

        socket = new Socket();

        try {

            socket.connect(
                    new InetSocketAddress(host, puerto),
                    5001
            );

            socket.setSoTimeout(10000);

            entrada = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            salida = new PrintWriter(
                    socket.getOutputStream(),
                    true,
                    StandardCharsets.UTF_8
            );

        } catch (IOException e) {

            try {
                socket.close();
            } catch (IOException ignored) {
            }

            throw e;
        }
    }

    public synchronized String enviar(String mensaje)
            throws IOException {

        if (mensaje == null
                || mensaje.isBlank()
                || mensaje.contains("\n")
                || mensaje.contains("\r")
                || mensaje.length() > MAX_MENSAJE) {

            throw new IllegalArgumentException(
                    "Solicitud no valida."
            );
        }

        if (!estaConectado()) {

            throw new IOException(
                    "No existe una conexion activa."
            );
        }

        try {

            salida.println(mensaje);

            if (salida.checkError()) {

                throw new IOException(
                        "No se pudo enviar la solicitud."
                );
            }

            String respuesta = entrada.readLine();

            if (respuesta == null) {

                throw new IOException(
                        "El servidor cerro la conexion."
                );
            }

            return respuesta;

        } catch (IOException e) {

            try {
                close();
            } catch (IOException ignored) {
            }

            throw e;
        }
    }

    public boolean ping() throws IOException {

        return "PONG".equals(enviar("PING"));
    }

    public String iniciarSesion(
            String correo,
            String contrasena)
            throws IOException {

        if (correo == null || correo.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar el correo."
            );
        }

        if (contrasena == null
                || contrasena.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar la contrasena."
            );
        }

        if (!socket.getInetAddress()
                .isLoopbackAddress()) {

            throw new IOException(
                    "Login no habilitado"
            );
        }

        String solicitud = "LOGIN|"
                + codificar(correo.trim()) + " "
                + codificar(contrasena);

        return enviar(solicitud);
    }

    public String consultarSesion()
            throws IOException {

        return enviar("SESION");
    }

    public String cerrarSesion()
            throws IOException {

        return enviar("LOGOUT");
    }

    public synchronized void desconectar()
            throws IOException {

        try {

            if (estaConectado()) {

                String respuesta = enviar("SALIR");

                if (!"ADIOS".equals(respuesta)) {

                    throw new IOException(
                            "Respuesta de cierre no valida."
                    );
                }
            }

        } finally {

            close();
        }
    }

    public boolean estaConectado() {

        return socket.isConnected()
                && !socket.isClosed();
    }

    private String codificar(String valor) {

        return Base64.getEncoder()
                .encodeToString(
                        valor.getBytes(
                                StandardCharsets.UTF_8
                        )
                );
    }

    @Override
    public synchronized void close()
            throws IOException {

        if (!socket.isClosed()) {
            socket.close();
        }
    }

    public static void main(String[] args) {

        try (ClienteSocket cliente
                = new ClienteSocket()) {

            System.out.println(
                    "Conectado al servidor."
            );

            System.out.println(
                    "Ping: " + cliente.ping()
            );

            cliente.desconectar();

            System.out.println(
                    "Conexion finalizada."
            );

        } catch (IOException e) {

            System.err.println(
                    "Error de conexion: "
                    + e.getMessage()
            );
        }
    }
}