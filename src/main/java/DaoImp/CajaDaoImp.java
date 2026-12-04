/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DaoImp;

import Dao.CajaDao;
import Model.Caja;
import ConnectionDB.ConexionDB;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mario
 */
public class CajaDaoImp implements CajaDao {

    private Caja convertir(ResultSet rs)
            throws SQLException {

        Caja item = new Caja();

        item.setIdCaja(rs.getInt("id_caja"));

        item.setIdSesion(
                rs.getObject("id_sesion", Integer.class));

        item.setIdUsuario(
                rs.getObject("id_usuario", Integer.class));

        item.setFechaInicio(
                rs.getObject("fecha_inicio", LocalDate.class));

        item.setFechaFin(
                rs.getObject("fecha_fin", LocalDate.class));

        item.setEstadoCaja(rs.getString("estado_caja"));

        return item;
    }

    @Override
    public boolean insertar(Caja caja) {

        String sql = "INSERT INTO caja "
                + "(id_sesion, id_usuario, fecha_inicio, "
                + "fecha_fin, estado_caja) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setObject(1, caja.getIdSesion(), Types.INTEGER);
            ps.setObject(2, caja.getIdUsuario(), Types.INTEGER);
            ps.setObject(3, caja.getFechaInicio(), Types.DATE);
            ps.setObject(4, caja.getFechaFin(), Types.DATE);
            ps.setString(5, caja.getEstadoCaja());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al insertar caja", ex);
        }
    }

    @Override
    public Caja buscarPorId(int idCaja) {

        String sql = "SELECT * FROM caja WHERE id_caja = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCaja);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? convertir(rs) : null;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al buscar caja", ex);
        }
    }

    @Override
    public List<Caja> listar() {

        String sql = "SELECT * FROM caja";

        List<Caja> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultados.add(convertir(rs));
            }

            return resultados;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar cajas", ex);
        }
    }

    @Override
    public List<Caja> listarPorUsuario(int idUsuario) {

        String sql = "SELECT * FROM caja "
                + "WHERE id_usuario = ?";

        List<Caja> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    resultados.add(convertir(rs));
                }

                return resultados;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar cajas por usuario", ex);
        }
    }

    @Override
    public List<Caja> listarPorEstado(String estado) {

        String sql = "SELECT * FROM caja "
                + "WHERE estado_caja = ?";

        List<Caja> resultados = new ArrayList<>();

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
                    "Error al listar cajas por estado", ex);
        }
    }

    @Override
    public boolean actualizar(Caja caja) {

        String sql = "UPDATE caja SET "
                + "id_sesion = ?, "
                + "id_usuario = ?, "
                + "fecha_inicio = ?, "
                + "fecha_fin = ?, "
                + "estado_caja = ? "
                + "WHERE id_caja = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setObject(1, caja.getIdSesion(), Types.INTEGER);
            ps.setObject(2, caja.getIdUsuario(), Types.INTEGER);
            ps.setObject(3, caja.getFechaInicio(), Types.DATE);
            ps.setObject(4, caja.getFechaFin(), Types.DATE);
            ps.setString(5, caja.getEstadoCaja());
            ps.setInt(6, caja.getIdCaja());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al actualizar caja", ex);
        }
    }

    @Override
    public boolean eliminar(int idCaja) {

        String sql = "DELETE FROM caja WHERE id_caja = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCaja);

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al eliminar caja", ex);
        }
    }
}
