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
import java.util.logging.Logger;

/**
 *
 * @author mario
 */
public class AutenticacionHandler {

    private static final Logger LOGGER
            = Logger.getLogger("SmartOrder.AutenticacionHandler");

    private static final Logger SEGURIDAD
            = Logger.getLogger("SmartOrder.Seguridad");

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

            SEGURIDAD.warning(
                    "Intento de inicio de sesion "
                    + "con formato incorrecto.");

            return "Error, formato incorrecto";
        }

        if (existeSesionActiva()) {

            SEGURIDAD.warning(
                    "Intento de iniciar una sesion duplicada. "
                    + "Usuario ID: "
                    + usuarioAutenticado.getIdUsuario());

            return "Error, ya se inicio una sesion";
        }

        if (!socket.getInetAddress().isLoopbackAddress()) {

            SEGURIDAD.warning(
                    "Inicio de sesion rechazado "
                    + "desde una conexion no autorizada.");

            return "Error, interrupcion del login";
        }

        String correo = decodificar(partes[1]);
        String contrasena = decodificar(partes[2]);

        Usuario usuario = loginService.verificarCredenciales(
                correo, contrasena);

        if (usuario == null) {

            SEGURIDAD.warning(
                    "Intento de inicio de sesion fallido. "
                    + "Credenciales incorrectas o acceso no habilitado.");

            return "Error, a ingresado una credencial mal";
        }

        autenticacionService.registrarIngreso(usuario);

        usuarioAutenticado = usuario;

        SEGURIDAD.info(
                "Inicio de sesion exitoso. "
                + "Usuario ID: " + usuario.getIdUsuario()
                + " | Rol ID: " + usuario.getIdRol());

        return respuestaUsuario(usuario);
    }

    public String cerrarSesion() {

        if (usuarioAutenticado == null) {

            SEGURIDAD.warning(
                    "Intento de cerrar una sesion inexistente.");

            return "Error, no hay sesiones activas";
        }

        SEGURIDAD.info(
                "Cierre de sesion. Usuario ID: "
                + usuarioAutenticado.getIdUsuario());

        usuarioAutenticado = null;

        return " Su sesion se ha cerrado";
    }

    private String consultarSesion() {

        if (!existeSesionActiva()) {

            SEGURIDAD.warning(
                    "Consulta de sesion sin autenticacion activa.");

            return "Error, usuario no encontrado";
        }

        return respuestaUsuario(usuarioAutenticado);
    }

    private String registrarUsuario(String[] partes) {

        if (!socket.getInetAddress().isLoopbackAddress()) {

            SEGURIDAD.warning(
                    "Registro de usuario rechazado "
                    + "desde una conexion no autorizada.");

            return "Error, registro no habilitado";
        }

        if (!existeSesionActiva()) {

            SEGURIDAD.warning(
                    "Intento de registrar usuario sin sesion activa.");

            return "Error, usuario no encontrado";
        }

        if (!esAdministrador()) {

            return "Error, no tienes los permisos";
        }

        if (partes.length != 6) {

            SEGURIDAD.warning(
                    "Solicitud de registro de usuario "
                    + "con formato incorrecto.");

            return "Error, a ingresado una credencial mal";
        }

        int idRol = Integer.parseInt(partes[1]);

        if (idRol <= 0 || rolService.buscarRol(idRol) == null) {

            SEGURIDAD.warning(
                    "Registro de usuario rechazado por rol invalido.");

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

            SEGURIDAD.info(
                    "Nuevo usuario registrado. "
                    + "Administrador ID: "
                    + usuarioAutenticado.getIdUsuario()
                    + " | Rol asignado ID: " + idRol);

            return "Usuario registrado correctamente";
        }

        LOGGER.warning(
                "No se pudo completar el registro del usuario.");

        return "No se pudo registrar el usuario";
    }

    private String registrarMiembro(String[] partes) {

        if (!socket.getInetAddress().isLoopbackAddress()) {

            SEGURIDAD.warning(
                    "Registro de miembro rechazado "
                    + "desde una conexion no autorizada.");

            return "Error, registro no habilitado";
        }

        if (partes.length != 5) {

            SEGURIDAD.warning(
                    "Registro de miembro con formato incorrecto.");

            return "Error, formato incorrecto";
        }

        try {

            boolean creado = usuarioService.registrarMiembro(
                    decodificar(partes[1]),
                    decodificar(partes[2]),
                    decodificar(partes[3]),
                    decodificar(partes[4]));

            if (creado) {

                SEGURIDAD.info(
                        "Nuevo miembro registrado correctamente.");

            } else {

                LOGGER.warning(
                        "No se pudo completar el registro del miembro.");
            }

            return creado
                    ? "Usuario registrado correctamente"
                    : "No se pudo registrar el usuario";

        } catch (IllegalArgumentException e) {

            SEGURIDAD.warning(
                    "Registro de miembro rechazado "
                    + "por datos invalidos.");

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

            SEGURIDAD.warning(
                    "Solicitud de asignacion de rol "
                    + "con formato incorrecto.");

            return "Error, formato incorrecto";
        }

        try {

            int idUsuario = Integer.parseInt(partes[1]);
            int idRol = Integer.parseInt(partes[2]);

            boolean asignado
                    = usuarioService.asignarRol(idUsuario, idRol);

            if (asignado) {

                SEGURIDAD.info(
                        "Rol asignado correctamente. "
                        + "Administrador ID: "
                        + usuarioAutenticado.getIdUsuario()
                        + " | Usuario afectado ID: " + idUsuario
                        + " | Nuevo rol ID: " + idRol);

            } else {

                SEGURIDAD.warning(
                        "No se pudo asignar el rol. "
                        + "Usuario ID: " + idUsuario
                        + " | Rol ID: " + idRol);
            }

            return asignado
                    ? "Rol asignado correctamente"
                    : "No se pudo asignar el rol";

        } catch (IllegalArgumentException e) {

            SEGURIDAD.warning(
                    "Asignacion de rol rechazada "
                    + "por datos invalidos.");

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

            SEGURIDAD.warning(
                    "Sesion invalidada. Usuario no encontrado. "
                    + "Usuario ID: "
                    + usuarioAutenticado.getIdUsuario());

            usuarioAutenticado = null;

            return false;
        }

        LocalDate hoy = LocalDate.now();

        if (usuarioActual.getFechaInicio() != null
                && usuarioActual.getFechaInicio().isAfter(hoy)) {

            SEGURIDAD.warning(
                    "Sesion invalidada por fecha de inicio. "
                    + "Usuario ID: "
                    + usuarioActual.getIdUsuario());

            usuarioAutenticado = null;

            return false;
        }

        if (usuarioActual.getFechaFinal() != null
                && !usuarioActual.getFechaFinal().isAfter(hoy)) {

            SEGURIDAD.warning(
                    "Sesion invalidada por fecha de vencimiento. "
                    + "Usuario ID: "
                    + usuarioActual.getIdUsuario());

            usuarioAutenticado = null;

            return false;
        }

        usuarioAutenticado = usuarioActual;

        return true;
    }

    public boolean tieneRol(String... rolesPermitidos) {

        if (!existeSesionActiva()) {

            SEGURIDAD.warning(
                    "Verificacion de permisos sin sesion activa.");

            return false;
        }

        Rol rol = rolService.buscarRol(
                usuarioAutenticado.getIdRol());

        if (rol == null) {

            SEGURIDAD.warning(
                    "Verificacion de permisos rechazada. "
                    + "Rol no encontrado. Usuario ID: "
                    + usuarioAutenticado.getIdUsuario());

            return false;
        }

        for (String rolPermitido : rolesPermitidos) {

            if (rolPermitido.equalsIgnoreCase(rol.getNombre())) {

                return true;
            }
        }

        SEGURIDAD.warning(
                "Verificacion de permisos no satisfecha. "
                + "Usuario ID: "
                + usuarioAutenticado.getIdUsuario()
                + " | Rol actual ID: "
                + usuarioAutenticado.getIdRol()
                + " | Roles requeridos: "
                + String.join(", ", rolesPermitidos));

        return false;
    }

    public boolean esAdministrador() {

        return tieneRol("Administrador");
    }

    public int obtenerIdUsuario() {

        if (!existeSesionActiva()) {

            SEGURIDAD.warning(
                    "Intento de obtener usuario sin autenticacion.");

            throw new IllegalStateException(
                    "Usuario no autenticado");
        }

        return usuarioAutenticado.getIdUsuario();
    }

    public void limpiarSesion() {

        if (usuarioAutenticado != null) {

            SEGURIDAD.info(
                    "Sesion finalizada. Usuario ID: "
                    + usuarioAutenticado.getIdUsuario());
        }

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
