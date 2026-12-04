/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DaoImp;

import Dao.InventarioDao;
import Model.Inventario;
import ConnectionDB.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mario
 */
public class InventarioDaoImp implements InventarioDao {

    private Inventario convertir(ResultSet rs)
            throws SQLException {

        Inventario item = new Inventario();

        item.setIdInventario(rs.getInt("id_inventario"));
        item.setDisponibilidad(rs.getString("disponibilidad"));

        item.setCantidad(
                rs.getObject("cantidad", Integer.class));

        boolean lleno = rs.getBoolean("inventario_lleno");

        item.setInventarioLleno(
                rs.wasNull() ? null : lleno);

        return item;
    }

    @Override
    public boolean insertar(Inventario inventario) {

        String sql = "INSERT INTO inventario "
                + "(disponibilidad, cantidad, inventario_lleno) "
                + "VALUES (?, ?, ?)";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, inventario.getDisponibilidad());
            ps.setObject(2, inventario.getCantidad(),
                    Types.INTEGER);
            ps.setObject(3, inventario.getInventarioLleno(),
                    Types.BOOLEAN);

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al insertar inventario", ex);
        }
    }

    @Override
    public Inventario buscarPorId(int idInventario) {

        String sql = "SELECT * FROM inventario "
                + "WHERE id_inventario = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idInventario);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? convertir(rs) : null;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al buscar inventario", ex);
        }
    }

    @Override
    public List<Inventario> listar() {

        String sql = "SELECT * FROM inventario";

        List<Inventario> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultados.add(convertir(rs));
            }

            return resultados;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar inventarios", ex);
        }
    }

    @Override
    public List<Inventario> listarPorDisponibilidad(
            String disponibilidad) {

        String sql = "SELECT * FROM inventario "
                + "WHERE disponibilidad = ?";

        List<Inventario> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, disponibilidad);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    resultados.add(convertir(rs));
                }

                return resultados;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar por disponibilidad", ex);
        }
    }

    @Override
    public boolean actualizar(Inventario inventario) {

        String sql = "UPDATE inventario SET "
                + "disponibilidad = ?, "
                + "cantidad = ?, "
                + "inventario_lleno = ? "
                + "WHERE id_inventario = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, inventario.getDisponibilidad());
            ps.setObject(2, inventario.getCantidad(),
                    Types.INTEGER);
            ps.setObject(3, inventario.getInventarioLleno(),
                    Types.BOOLEAN);
            ps.setInt(4, inventario.getIdInventario());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al actualizar inventario", ex);
        }
    }

    @Override
    public boolean eliminar(int idInventario) {

        String sql = "DELETE FROM inventario "
                + "WHERE id_inventario = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idInventario);

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al eliminar inventario", ex);
        }
    }
}
