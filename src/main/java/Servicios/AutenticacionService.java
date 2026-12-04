/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.AccesoDao;
import Model.RegistroAcceso;
import Model.Usuario;

import java.util.List;
import java.util.Objects;

/**
 *
 * @author casti
 */
public class AutenticacionService {

    private final AccesoDao accesoDao;

    public AutenticacionService(AccesoDao accesoDao) {
        this.accesoDao = Objects.requireNonNull(accesoDao);
    }

    public void registrarIngreso(Usuario usuario) {

        if (usuario == null || usuario.getIdUsuario() <= 0) {

            throw new IllegalArgumentException(
                    "Usuario no valido.");
        }

        RegistroAcceso acceso = new RegistroAcceso();

        acceso.setIdUsuario(usuario.getIdUsuario());

        if (!accesoDao.insertar(acceso)) {

            throw new IllegalStateException(
                    "No se pudo registrar el acceso.");
        }
    }

    public List<RegistroAcceso> listarAccesos() {

        return accesoDao.listar();
    }

    public List<RegistroAcceso> listarAccesosDeUsuario(
            int idUsuario) {

        if (idUsuario <= 0) {

            throw new IllegalArgumentException(
                    "ID de usuario no valido.");
        }

        return accesoDao.listarPorUsuario(idUsuario);
    }
}
