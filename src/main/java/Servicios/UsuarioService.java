/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.RolDao;
import Dao.UsuarioDao;
import Model.Rol;
import Model.Usuario;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.nio.charset.StandardCharsets;
import org.mindrot.jbcrypt.BCrypt;

/**
 *
 * @author mario
 */
public class UsuarioService {

    private final UsuarioDao usuarioDao;
    private final RolDao rolDao;

    public UsuarioService(UsuarioDao usuarioDao) {
        this(usuarioDao, null);
    }

    public UsuarioService(UsuarioDao usuarioDao, RolDao rolDao) {
        this.usuarioDao = Objects.requireNonNull(usuarioDao);
        this.rolDao = rolDao;
    }

    public boolean registrarMiembro(String nombre, String apellido,
            String correo, String contrasena) {

        Rol rolBase = new RolService(exigirRolDao()).obtenerRolBase();

        Usuario usuario = new Usuario();
        usuario.setIdRol(rolBase.getIdRol());
        usuario.setNombre(nombre);
        usuario.setApellido(apellido);
        usuario.setCorreo(correo);
        usuario.setContrasena(contrasena);

        return registrar(usuario);
    }

    public boolean asignarRol(int idUsuarioObjetivo, int idRolNuevo) {

        validarId(idUsuarioObjetivo);

        RolDao dao = exigirRolDao();

        Rol rolNuevo = dao.buscarPorId(idRolNuevo);

        if (rolNuevo == null) {

            throw new IllegalArgumentException(
                    "El rol seleccionado no existe.");
        }

        Usuario objetivo = usuarioDao.buscarPorId(idUsuarioObjetivo);

        if (objetivo == null) {

            throw new IllegalArgumentException(
                    "El usuario no existe.");
        }

        if (objetivo.getIdRol() == idRolNuevo) {

            return true;
        }

        Rol rolAdmin = dao.buscarPorNombre(
                RolService.ROL_ADMINISTRADOR);

        if (rolAdmin != null
                && objetivo.getIdRol() == rolAdmin.getIdRol()
                && idRolNuevo != rolAdmin.getIdRol()) {

            long admins = usuarioDao.listar().stream()
                    .filter(u -> u.getIdRol() == rolAdmin.getIdRol())
                    .count();

            if (admins <= 1) {

                throw new IllegalArgumentException(
                        "No se puede quitar el ultimo administrador.");
            }
        }

        objetivo.setIdRol(idRolNuevo);

        return usuarioDao.actualizar(objetivo);
    }

    private RolDao exigirRolDao() {

        if (rolDao == null) {

            throw new IllegalStateException(
                    "UsuarioService requiere RolDao para esta operacion.");
        }

        return rolDao;
    }

    public boolean registrar(Usuario usuario) {

        validarUsuario(usuario);

        Usuario existente = usuarioDao.buscarPorCorreo(
                usuario.getCorreo());

        if (existente != null) {

            throw new IllegalArgumentException(
                    "El correo ya esta registrado.");
        }

        if (usuario.getFechaInicio() == null) {

            usuario.setFechaInicio(LocalDate.now());
        }

        validarFechas(usuario);

        usuario.setContrasena(
                generarHash(usuario.getContrasena()));

        return usuarioDao.insertar(usuario);
    }

    public Usuario buscarPorId(int idUsuario) {

        validarId(idUsuario);

        return usuarioDao.buscarPorId(idUsuario);
    }

    public Usuario buscarPorCorreo(String correo) {

        if (correo == null || correo.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar un correo.");
        }

        return usuarioDao.buscarPorCorreo(correo.trim());
    }

    public List<Usuario> listar() {

        return usuarioDao.listar();
    }

    public boolean actualizar(Usuario usuario) {

        validarUsuario(usuario);
        validarId(usuario.getIdUsuario());
        validarFechas(usuario);

        Usuario existente = usuarioDao.buscarPorCorreo(
                usuario.getCorreo());

        if (existente != null
                && existente.getIdUsuario()
                != usuario.getIdUsuario()) {

            throw new IllegalArgumentException(
                    "El correo pertenece a otro usuario.");
        }

        Usuario actual = usuarioDao.buscarPorId(
                usuario.getIdUsuario());

        if (actual == null) {
            return false;
        }

        if (!Objects.equals(
                usuario.getContrasena(),
                actual.getContrasena())) {

            usuario.setContrasena(
                    generarHash(usuario.getContrasena()));
        }

        return usuarioDao.actualizar(usuario);
    }

    public boolean eliminar(int idUsuario) {

        validarId(idUsuario);

        return usuarioDao.eliminar(idUsuario);
    }

    public boolean desactivar(int idUsuario) {

        validarId(idUsuario);

        Usuario usuario
                = usuarioDao.buscarPorId(idUsuario);

        if (usuario == null) {
            return false;
        }

        usuario.setFechaFinal(LocalDate.now());

        return usuarioDao.actualizar(usuario);
    }

    public boolean activar(int idUsuario) {

        validarId(idUsuario);

        Usuario usuario
                = usuarioDao.buscarPorId(idUsuario);

        if (usuario == null) {
            return false;
        }

        usuario.setFechaInicio(LocalDate.now());
        usuario.setFechaFinal(null);

        return usuarioDao.actualizar(usuario);
    }

    private String generarHash(String contrasena) {

        if (contrasena == null || contrasena.isBlank()) {

            throw new IllegalArgumentException(
                    "La contrasena es obligatoria.");
        }

        if (contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "La contrasena es demasiado larga.");
        }

        return BCrypt.hashpw(
                contrasena,
                BCrypt.gensalt(12));
    }

    private void validarUsuario(Usuario usuario) {

        if (usuario == null) {

            throw new IllegalArgumentException(
                    "Usuario no valido.");
        }

        if (usuario.getIdRol() <= 0) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un rol.");
        }

        if (usuario.getNombre() == null
                || usuario.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre es obligatorio.");
        }

        if (usuario.getApellido() == null
                || usuario.getApellido().isBlank()) {

            throw new IllegalArgumentException(
                    "El apellido es obligatorio.");
        }

        if (usuario.getCorreo() == null
                || !usuario.getCorreo().trim().matches(
                        "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {

            throw new IllegalArgumentException(
                    "El correo no es valido.");
        }

        if (usuario.getContrasena() == null
                || usuario.getContrasena().isBlank()) {

            throw new IllegalArgumentException(
                    "La contrasena es obligatoria.");
        }

        usuario.setNombre(usuario.getNombre().trim());
        usuario.setApellido(usuario.getApellido().trim());
        usuario.setCorreo(usuario.getCorreo().trim());
    }

    private void validarFechas(Usuario usuario) {

        if (usuario.getFechaInicio() != null
                && usuario.getFechaFinal() != null
                && usuario.getFechaFinal().isBefore(
                        usuario.getFechaInicio())) {

            throw new IllegalArgumentException(
                    "La fecha final no puede ser anterior "
                    + "a la fecha de inicio.");
        }
    }

    private void validarId(int idUsuario) {

        if (idUsuario <= 0) {

            throw new IllegalArgumentException(
                    "ID de usuario no valido.");
        }
    }
}
