/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;

import Model.Reserva;
import java.util.List;

/**
 *
 * @author mario
 */
public interface ReservaDao {

    boolean insertar(Reserva reserva);

    Reserva buscarPorId(int idReserva);

    List<Reserva> listar();

    List<Reserva> listarPorCliente(int idCliente);

    List<Reserva> listarPorMesa(int idMesa);

    boolean actualizar(Reserva reserva);

    boolean eliminar(int idReserva);
}
