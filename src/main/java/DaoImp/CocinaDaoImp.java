/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DaoImp;

import Dao.CocinaDao;
import Model.Cocina;
import ConnectionDB.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mario
 */
public class CocinaDaoImp implements CocinaDao {

    private Cocina convertir(ResultSet rs)
            throws SQLException {

        Cocina item = new Cocina();

        item.setIdCocina(rs.getInt("id_cocina"));
        item.setNombre(rs.getString("nombre"));
        item.setArea(rs.getString("area"));
        item.setEstado(rs.getString("estado"));

        return item;
    }

    @Override
    public boolean insertar(Cocina cocina) {

        String sql = "INSERT INTO cocina "
                + "(nombre, area, estado) VALUES (?, ?, ?)";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, cocina.getNombre());
            ps.setString(2, cocina.getArea());
            ps.setString(3, cocina.getEstado());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al insertar cocina", ex);
        }
    }

    @Override
    public Cocina buscarPorId(int idCocina) {

        String sql = "SELECT * FROM cocina "
                + "WHERE id_cocina = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCocina);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? convertir(rs) : null;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al buscar cocina", ex);
        }
    }

    @Override
    public List<Cocina> listar() {

        String sql = "SELECT * FROM cocina";

        List<Cocina> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultados.add(convertir(rs));
            }

            return resultados;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar cocinas", ex);
        }
    }

    @Override
    public List<Cocina> listarPorEstado(String estado) {

        String sql = "SELECT * FROM cocina WHERE estado = ?";

        List<Cocina> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, estado);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    resultados.add(convertir(rs));
                }

                return resultados;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar cocinas por estado", ex);
        }
    }

    @Override
    public boolean actualizar(Cocina cocina) {

        String sql = "UPDATE cocina SET "
                + "nombre = ?, area = ?, estado = ? "
                + "WHERE id_cocina = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, cocina.getNombre());
            ps.setString(2, cocina.getArea());
            ps.setString(3, cocina.getEstado());
            ps.setInt(4, cocina.getIdCocina());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al actualizar cocina", ex);
        }
    }

    @Override
    public boolean eliminar(int idCocina) {

        String sql = "DELETE FROM cocina WHERE id_cocina = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCocina);

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al eliminar cocina", ex);
        }
    }
}
