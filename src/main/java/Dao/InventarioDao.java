/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;

import Model.Inventario;
import java.util.List;

/**
 *
 * @author mario
 */
public interface InventarioDao {

    boolean insertar(Inventario inventario);

    Inventario buscarPorId(int idInventario);

    List<Inventario> listar();

    List<Inventario> listarPorDisponibilidad(
            String disponibilidad);

    boolean actualizar(Inventario inventario);

    boolean eliminar(int idInventario);
}
