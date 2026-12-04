/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;

import Model.Caja;
import java.util.List;

/**
 *
 * @author mario
 */
public interface CajaDao {

    boolean insertar(Caja caja);

    Caja buscarPorId(int idCaja);

    List<Caja> listar();

    List<Caja> listarPorUsuario(int idUsuario);

    List<Caja> listarPorEstado(String estado);

    boolean actualizar(Caja caja);

    boolean eliminar(int idCaja);
}
