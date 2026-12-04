/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DaoImp;

import Dao.PagoDao;
import Model.Pago;
import ConnectionDB.ConexionDB;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mario
 */
public class PagoDaoImp implements PagoDao {

    private Pago convertir(ResultSet rs)
            throws SQLException {

        Pago item = new Pago();

        item.setIdPago(rs.getInt("id_pago"));

        item.setIdPedido(
                rs.getObject("id_pedido", Integer.class));

        item.setMetodoPago(rs.getString("metodo_pago"));
        item.setMonto(rs.getDouble("monto"));

        item.setFechaPago(
                rs.getObject("fecha_hora", LocalDateTime.class));

        return item;
    }

    @Override
    public boolean insertar(Pago pago) {

        String sql = "INSERT INTO pago "
                + "(id_pedido, metodo_pago, monto, fecha_hora) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setObject(1, pago.getIdPedido(), Types.INTEGER);
            ps.setString(2, pago.getMetodoPago());
            ps.setDouble(3, pago.getMonto());
            ps.setObject(4, pago.getFechaPago(), Types.TIMESTAMP);

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al insertar pago", ex);
        }
    }

    @Override
    public Pago buscarPorId(int idPago) {

        String sql = "SELECT * FROM pago WHERE id_pago = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idPago);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? convertir(rs) : null;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al buscar pago", ex);
        }
    }

    @Override
    public List<Pago> listar() {

        String sql = "SELECT * FROM pago";

        List<Pago> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultados.add(convertir(rs));
            }

            return resultados;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar pagos", ex);
        }
    }

    @Override
    public List<Pago> listarPorPedido(int idPedido) {

        String sql = "SELECT * FROM pago "
                + "WHERE id_pedido = ?";

        List<Pago> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    resultados.add(convertir(rs));
                }

                return resultados;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar pagos por pedido", ex);
        }
    }

    @Override
    public boolean actualizar(Pago pago) {

        String sql = "UPDATE pago SET "
                + "id_pedido = ?, "
                + "metodo_pago = ?, "
                + "monto = ?, "
                + "fecha_hora = ? "
                + "WHERE id_pago = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setObject(1, pago.getIdPedido(), Types.INTEGER);
            ps.setString(2, pago.getMetodoPago());
            ps.setDouble(3, pago.getMonto());
            ps.setObject(4, pago.getFechaPago(), Types.TIMESTAMP);
            ps.setInt(5, pago.getIdPago());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al actualizar pago", ex);
        }
    }

    @Override
    public boolean eliminar(int idPago) {

        String sql = "DELETE FROM pago WHERE id_pago = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idPago);

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al eliminar pago", ex);
        }
    }
}
