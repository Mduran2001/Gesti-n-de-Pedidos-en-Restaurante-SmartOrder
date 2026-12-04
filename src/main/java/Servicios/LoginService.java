/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.UsuarioDao;
import Model.Usuario;

import java.time.LocalDate;
import java.util.Objects;

/**
 *
 * @author casti
 */
public class LoginService {

    private final UsuarioDao usuarioDao;

    public LoginService(UsuarioDao usuarioDao) {
        this.usuarioDao = Objects.requireNonNull(usuarioDao);
    }

    public Usuario verificarCredenciales(
            String correo, String contrasena) {

        if (correo == null || correo.isBlank()
                || contrasena == null
                || contrasena.isBlank()) {

            return null;
        }

        Usuario usuario
                = usuarioDao.buscarPorCorreo(correo.trim());

        if (usuario == null) {
            return null;
        }

        if (!contrasena.equals(usuario.getContrasena())) {
            return null;
        }

        LocalDate hoy = LocalDate.now();

        if (usuario.getFechaInicio() != null
                && usuario.getFechaInicio().isAfter(hoy)) {

            return null;
        }

        if (usuario.getFechaFinal() != null
                && !usuario.getFechaFinal().isAfter(hoy)) {

            return null;
        }

        return usuario;
    }
}
