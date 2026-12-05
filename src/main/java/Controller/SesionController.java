package Controller;

import Sockets.ClienteSocket;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * @author Nacho
 */
public final class SesionController {

    private static final SesionController INSTANCIA
            = new SesionController();

    public static SesionController obtener() {

        return INSTANCIA;
    }

    private ClienteSocket cliente;
    private boolean autenticado;
    private boolean administrador;
    private int idUsuario;
    private String nombreCompleto = "";
    private String correo = "";
    private String rol = "";

    private SesionController() {
    }

    private synchronized ClienteSocket conexion() throws IOException {

        if (cliente == null || !cliente.estaConectado()) {

            cliente = new ClienteSocket();

            limpiarDatos();
        }

        return cliente;
    }

    public RegistroController registro() throws IOException {

        return new RegistroController(conexion());
    }

    public UsuarioController usuarios() throws IOException {

        return new UsuarioController(conexion());
    }

    public MesaConsultaController mesas() throws IOException {

        return new MesaConsultaController(conexion());
    }

    public synchronized String iniciarSesion(
            String correo, String contrasena) throws IOException {

        ClienteSocket c = conexion();

        String respuesta = new LoginController(c)
                .iniciarSesion(correo, contrasena);

        if (respuesta == null || !respuesta.startsWith("OK")) {

            return (respuesta == null || respuesta.isBlank())
                    ? "No se pudo iniciar sesion."
                    : respuesta;
        }

        String[] t = respuesta.substring(2).trim().split(" ");

        if (t.length < 5) {

            return "Respuesta invalida del servidor.";
        }

        idUsuario = Integer.parseInt(t[0]);
        nombreCompleto = (decodificar(t[2]) + " "
                + decodificar(t[3])).trim();
        this.correo = decodificar(t[4]);
        this.rol = t.length >= 6 ? decodificar(t[5]) : "";
        autenticado = true;

        administrador = consultarSiEsAdministrador(c);

        return null;
    }

    public synchronized void cerrarSesion() {

        if (cliente != null) {

            try {

                if (autenticado) {

                    new LoginController(cliente).cerrarSesion();
                }

                cliente.desconectar();

            } catch (IOException ignorada) {

            }
        }

        cliente = null;

        limpiarDatos();
    }

    public synchronized boolean estaAutenticado() {

        return autenticado;
    }

    public synchronized boolean esAdministrador() {

        return autenticado && administrador;
    }

    public synchronized String getRol() {

        return rol;
    }

    public synchronized boolean esCliente() {

        return autenticado && "Cliente".equalsIgnoreCase(rol);
    }

    public synchronized boolean esCocinero() {

        return autenticado && "Cocinero".equalsIgnoreCase(rol);
    }

    /**
     * Quien puede cambiar el estado de los pedidos en Cocina
     * (En preparacion / Listo / Cerrar pedido).
     */
    public synchronized boolean puedeGestionarCocina() {

        return esAdministrador() || esCocinero();
    }

    public synchronized int getIdUsuario() {

        return idUsuario;
    }

    public synchronized String getNombreCompleto() {

        return nombreCompleto;
    }

    public synchronized String getCorreo() {

        return correo;
    }

    private boolean consultarSiEsAdministrador(ClienteSocket c) {

        try {

            new UsuarioController(c).listarRoles();

            return true;

        } catch (IOException | RuntimeException e) {

            return false;
        }
    }

    private void limpiarDatos() {

        autenticado = false;
        administrador = false;
        idUsuario = 0;
        nombreCompleto = "";
        correo = "";
        rol = "";
    }

    private String decodificar(String valor) {

        return new String(
                Base64.getDecoder().decode(valor),
                StandardCharsets.UTF_8);
    }
}