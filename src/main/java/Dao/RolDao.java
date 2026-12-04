/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;

import Model.Rol;
import java.util.List;

/**
 *
 * @author mario
 */
public interface RolDao {

    boolean insertar(Rol rol);

    Rol buscarPorId(int idRol);

    List<Rol> listar();

    boolean actualizar(Rol rol);

    boolean eliminar(int idRol);
}
