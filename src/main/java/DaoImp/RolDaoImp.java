package DaoImp;

import Dao.RolDao;
import Model.Rol;
import ConnectionDB.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mario
 */
public class RolDaoImp implements RolDao {

    private Rol convertir(ResultSet rs)
            throws SQLException {

        Rol item = new Rol();

        item.setIdRol(rs.getInt("id_rol"));
        item.setNombre(rs.getString("nombre_rol"));

        return item;
    }

    @Override
    public boolean insertar(Rol rol) {

        String sql = "INSERT INTO rol "
                + "(nombre_rol) VALUES (?)";

        try (Connection cn = ConexionDB.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, rol.getNombre());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {

            throw new IllegalStateException(
                    "Error al insertar rol", ex);
        }
    }

    @Override
    public Rol buscarPorId(int idRol) {

        String sql = "SELECT id_rol, nombre_rol "
                + "FROM rol WHERE id_rol = ?";

        try (Connection cn = ConexionDB.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idRol);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? convertir(rs) : null;
            }

        } catch (SQLException ex) {

            throw new IllegalStateException(
                    "Error al buscar rol", ex);
        }
    }

    @Override
    public Rol buscarPorNombre(String nombre) {

        String sql = "SELECT id_rol, nombre_rol "
                + "FROM rol WHERE nombre_rol = ? "
                + "ORDER BY id_rol LIMIT 1";

        try (Connection cn = ConexionDB.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, nombre);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? convertir(rs) : null;
            }

        } catch (SQLException ex) {

            throw new IllegalStateException(
                    "Error al buscar rol por nombre", ex);
        }
    }

    @Override
    public List<Rol> listar() {

        String sql = "SELECT id_rol, nombre_rol "
                + "FROM rol";

        List<Rol> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                resultados.add(convertir(rs));
            }

            return resultados;

        } catch (SQLException ex) {

            throw new IllegalStateException(
                    "Error al listar roles", ex);
        }
    }

    @Override
    public boolean actualizar(Rol rol) {

        String sql = "UPDATE rol SET nombre_rol = ? "
                + "WHERE id_rol = ?";

        try (Connection cn = ConexionDB.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, rol.getNombre());
            ps.setInt(2, rol.getIdRol());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {

            throw new IllegalStateException(
                    "Error al actualizar rol", ex);
        }
    }

    @Override
    public boolean eliminar(int idRol) {

        String sql = "DELETE FROM rol WHERE id_rol = ?";

        try (Connection cn = ConexionDB.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idRol);

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {

            throw new IllegalStateException(
                    "Error al eliminar rol", ex);
        }
    }
}