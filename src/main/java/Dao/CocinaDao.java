/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;

import Model.Cocina;
import java.util.List;

/**
 *
 * @author mario
 */
public interface CocinaDao {

    boolean insertar(Cocina cocina);

    Cocina buscarPorId(int idCocina);

    List<Cocina> listar();

    List<Cocina> listarPorEstado(String estado);

    boolean actualizar(Cocina cocina);

    boolean eliminar(int idCocina);
}
