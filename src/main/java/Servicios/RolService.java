/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.RolDao;
import Model.Rol;

import java.util.List;
import java.util.Objects;

/**
 *
 * @author mario
 */
public class RolService {

    public static final String ROL_ADMINISTRADOR = "Administrador";
    public static final String ROL_BASE = "Cliente";

    private final RolDao rolDao;

    public RolService(RolDao rolDao) {
        this.rolDao = Objects.requireNonNull(rolDao);
    }

    public boolean registrarRol(Rol rol) {

        validarRol(rol);

        return rolDao.insertar(rol);
    }

    public Rol buscarRol(int idRol) {

        validarId(idRol);

        return rolDao.buscarPorId(idRol);
    }

    public Rol obtenerRolBase() {

        Rol rol = rolDao.buscarPorNombre(ROL_BASE);

        if (rol == null) {

            throw new IllegalStateException(
                    "No existe el rol base '" + ROL_BASE
                    + "'. Ejecute el script 01_roles_y_admin.sql.");
        }

        return rol;
    }

    public List<Rol> listarRoles() {

        return rolDao.listar();
    }

    public boolean actualizarRol(Rol rol) {

        validarRol(rol);
        validarId(rol.getIdRol());

        return rolDao.actualizar(rol);
    }

    public boolean eliminarRol(int idRol) {

        validarId(idRol);

        return rolDao.eliminar(idRol);
    }

    private void validarRol(Rol rol) {

        if (rol == null) {

            throw new IllegalArgumentException(
                    "Rol no valido.");
        }

        if (rol.getNombre() == null
                || rol.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre del rol es obligatorio.");
        }

        rol.setNombre(rol.getNombre().trim());
    }

    private void validarId(int idRol) {

        if (idRol <= 0) {

            throw new IllegalArgumentException(
                    "ID de rol no valido.");
        }
    }
}