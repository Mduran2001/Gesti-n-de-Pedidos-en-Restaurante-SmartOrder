package ClientHandler;

import DaoImp.UsuarioDaoImp;
import DaoImp.AccesoDaoImp;
import DaoImp.RolDaoImp;

import Servicios.LoginService;
import Servicios.AutenticacionService;
import Servicios.UsuarioService;
import Servicios.RolService;

import Model.Usuario;
import Model.Rol;

import java.net.Socket;
import java.util.List;
import java.time.LocalDate;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 *
 * @author mario
 */
public class AutenticacionHandler {

    private final Socket socket;

    private final LoginService loginService;
    private final AutenticacionService autenticacionService;
    private final UsuarioService usuarioService;
    private final RolService rolService;

    private Usuario usuarioAutenticado;

    public AutenticacionHandler(Socket socket) {

        this.socket = socket;

        this.loginService = new LoginService(
                new UsuarioDaoImp());

        this.autenticacionService = new AutenticacionService(
                new AccesoDaoImp());

        this.usuarioService = new UsuarioService(
                new UsuarioDaoImp(),
                new RolDaoImp());

        this.rolService = new RolService(
                new RolDaoImp());
    }

    public String procesar(String comando, String[] partes) {

        return switch (comando) {

            case "LOGIN" ->
                iniciarSesion(partes);

            case "LOGOUT" ->
                cerrarSesion();

            case "SESION" ->
                consultarSesion();

            case "REGISTRAR_USUARIO" ->
                registrarUsuario(partes);

            case "REGISTRAR_MIEMBRO" ->
                registrarMiembro(partes);

            case "LISTAR_USUARIOS" ->
                listarUsuarios();

            case "LISTAR_ROLES" ->
                listarRoles();

            case "ASIGNAR_ROL" ->
                asignarRol(partes);

            default ->
                "Error Comando no reconocido";
        };
    }

    private String iniciarSesion(String[] partes) {

        if (partes.length != 3) {
            return "Error, formato incorrecto";
        }

        if (existeSesionActiva()) {
            return "Error, ya se inicio una sesion";
        }

        if (!socket.getInetAddress().isLoopbackAddress()) {
            return "Error, interrupcion del login";
        }

        String correo = decodificar(partes[1]);
        String contrasena = decodificar(partes[2]);

        Usuario usuario = loginService.verificarCredenciales(
                correo, contrasena);

        if (usuario == null) {
            return "Error, a ingresado una credencial mal";
        }

        autenticacionService.registrarIngreso(usuario);

        usuarioAutenticado = usuario;

        return respuestaUsuario(usuario);
    }

    public String cerrarSesion() {

        if (usuarioAutenticado == null) {
            return "Error, no hay sesiones activas";
        }

        usuarioAutenticado = null;

        return " Su sesion se ha cerrado";
    }

    private String consultarSesion() {

        if (!existeSesionActiva()) {
            return "Error, usuario no encontrado";
        }

        return respuestaUsuario(usuarioAutenticado);
    }

    private String registrarUsuario(String[] partes) {

        if (!socket.getInetAddress().isLoopbackAddress()) {
            return "Error, registro no habilitado";
        }

        if (!existeSesionActiva()) {
            return "Error, usuario no encontrado";
        }

        if (!esAdministrador()) {
            return "Error, no tienes los permisos";
        }

        if (partes.length != 6) {
            return "Error, a ingresado una credencial mal";
        }

        int idRol = Integer.parseInt(partes[1]);

        if (idRol <= 0 || rolService.buscarRol(idRol) == null) {
            return "Rol invalido";
        }

        Usuario usuario = new Usuario();

        usuario.setIdRol(idRol);
        usuario.setNombre(decodificar(partes[2]));
        usuario.setApellido(decodificar(partes[3]));
        usuario.setCorreo(decodificar(partes[4]));
        usuario.setContrasena(decodificar(partes[5]));
        usuario.setFechaInicio(LocalDate.now());

        if (usuarioService.registrar(usuario)) {
            return "Usuario registrado correctamente";
        }

        return "No se pudo registrar el usuario";
    }

    private String registrarMiembro(String[] partes) {

        if (!socket.getInetAddress().isLoopbackAddress()) {
            return "Error, registro no habilitado";
        }

        if (partes.length != 5) {
            return "Error, formato incorrecto";
        }

        try {

            boolean creado = usuarioService.registrarMiembro(
                    decodificar(partes[1]),
                    decodificar(partes[2]),
                    decodificar(partes[3]),
                    decodificar(partes[4]));

            return creado
                    ? "Usuario registrado correctamente"
                    : "No se pudo registrar el usuario";

        } catch (IllegalArgumentException e) {

            return "Error, " + e.getMessage();
        }
    }

    private String listarUsuarios() {

        if (!esAdministrador()) {
            return "Error, no tienes los permisos";
        }

        List<Usuario> usuarios = usuarioService.listar();

        StringBuilder respuesta = new StringBuilder("OK");

        boolean primero = true;

        for (Usuario u : usuarios) {

            respuesta.append(primero ? "" : ";");
            primero = false;

            respuesta.append(u.getIdUsuario()).append(" ")
                    .append(u.getIdRol()).append(" ")
                    .append(codificar(u.getNombre())).append(" ")
                    .append(codificar(u.getApellido())).append(" ")
                    .append(codificar(u.getCorreo()));
        }

        return respuesta.toString();
    }

    private String listarRoles() {

        if (!esAdministrador()) {
            return "Error, no tienes los permisos";
        }

        StringBuilder respuesta = new StringBuilder("OK");

        boolean primero = true;

        for (Rol r : rolService.listarRoles()) {

            respuesta.append(primero ? "" : ";");
            primero = false;

            respuesta.append(r.getIdRol()).append(" ")
                    .append(codificar(r.getNombre()));
        }

        return respuesta.toString();
    }

    private String asignarRol(String[] partes) {

        if (!esAdministrador()) {
            return "Error, no tienes los permisos";
        }

        if (partes.length != 3) {
            return "Error, formato incorrecto";
        }

        try {

            int idUsuario = Integer.parseInt(partes[1]);
            int idRol = Integer.parseInt(partes[2]);

            return usuarioService.asignarRol(idUsuario, idRol)
                    ? "Rol asignado correctamente"
                    : "No se pudo asignar el rol";

        } catch (IllegalArgumentException e) {

            return "Error, " + e.getMessage();
        }
    }

    public boolean existeSesionActiva() {

        if (usuarioAutenticado == null) {
            return false;
        }

        Usuario usuarioActual = usuarioService.buscarPorId(
                usuarioAutenticado.getIdUsuario());

        if (usuarioActual == null) {

            usuarioAutenticado = null;
            return false;
        }

        LocalDate hoy = LocalDate.now();

        if (usuarioActual.getFechaInicio() != null
                && usuarioActual.getFechaInicio().isAfter(hoy)) {

            usuarioAutenticado = null;
            return false;
        }

        if (usuarioActual.getFechaFinal() != null
                && !usuarioActual.getFechaFinal().isAfter(hoy)) {

            usuarioAutenticado = null;
            return false;
        }

        usuarioAutenticado = usuarioActual;

        return true;
    }

    public boolean esAdministrador() {

        if (!existeSesionActiva()) {
            return false;
        }

        Rol rol = rolService.buscarRol(
                usuarioAutenticado.getIdRol());

        return rol != null
                && "Administrador".equalsIgnoreCase(
                        rol.getNombre());
    }

    public int obtenerIdUsuario() {

        if (!existeSesionActiva()) {

            throw new IllegalStateException(
                    "Usuario no autenticado");
        }

        return usuarioAutenticado.getIdUsuario();
    }

    public void limpiarSesion() {

        usuarioAutenticado = null;
    }

       private String respuestaUsuario(Usuario usuario) {

        Rol rol = rolService.buscarRol(usuario.getIdRol());

        String nombreRol = rol == null ? "" : rol.getNombre();

        return "OK"
                + usuario.getIdUsuario() + " "
                + usuario.getIdRol() + " "
                + codificar(usuario.getNombre()) + " "
                + codificar(usuario.getApellido()) + " "
                + codificar(usuario.getCorreo()) + " "
                + codificar(nombreRol);
    }
    private String codificar(String valor) {

        return Base64.getEncoder().encodeToString(
                (valor == null ? "" : valor)
                        .getBytes(StandardCharsets.UTF_8));
    }

    private String decodificar(String valor) {

        return new String(
                Base64.getDecoder().decode(valor),
                StandardCharsets.UTF_8);
    }
}