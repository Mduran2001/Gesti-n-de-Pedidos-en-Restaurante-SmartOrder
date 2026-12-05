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

    Rol buscarPorNombre(String nombre);

    List<Rol> listar();

    boolean actualizar(Rol rol);

    boolean eliminar(int idRol);
}