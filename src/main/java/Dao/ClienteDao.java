/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;

import Model.Cliente;
import java.util.List;

/**
 *
 * @author mario
 */
public interface ClienteDao {

    boolean insertar(Cliente cliente);

    Cliente buscarPorId(int idCliente);

    Cliente buscarPorCorreo(String correo);

    List<Cliente> listar();

    boolean actualizar(Cliente cliente);

    boolean eliminar(int idCliente);
}
