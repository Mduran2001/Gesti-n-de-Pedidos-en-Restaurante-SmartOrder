/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DaoImp;

import Dao.PedidoDao;
import Model.Pedido;
import ConnectionDB.ConexionDB;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mario
 */
public class PedidoDaoImp implements PedidoDao {

    private Pedido convertir(ResultSet rs)
            throws SQLException {

        Pedido item = new Pedido();

        item.setIdPedido(rs.getInt("id_pedido"));

        item.setIdCliente(
                rs.getObject("id_cliente", Integer.class));

        item.setIdUsuario(
                rs.getObject("id_usuario", Integer.class));

        item.setIdMesa(
                rs.getObject("id_mesa", Integer.class));

        item.setIdReserva(
                rs.getObject("id_reserva", Integer.class));

        item.setTipoPedido(rs.getString("tipo_pedido"));
        item.setEstado(rs.getString("estado_pedido"));

        item.setFechaPedido(
                rs.getObject("fecha_pedido", LocalDate.class));

        return item;
    }

    @Override
    public boolean insertar(Pedido pedido) {

        String sql = "INSERT INTO pedido "
                + "(id_cliente, id_usuario, id_mesa, "
                + "id_reserva, tipo_pedido, estado_pedido, "
                + "fecha_pedido) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setObject(1, pedido.getIdCliente(), Types.INTEGER);
            ps.setObject(2, pedido.getIdUsuario(), Types.INTEGER);
            ps.setObject(3, pedido.getIdMesa(), Types.INTEGER);
            ps.setObject(4, pedido.getIdReserva(), Types.INTEGER);
            ps.setString(5, pedido.getTipoPedido());
            ps.setString(6, pedido.getEstado());
            ps.setObject(7, pedido.getFechaPedido(), Types.DATE);

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al insertar pedido", ex);
        }
    }

    @Override
    public Pedido buscarPorId(int idPedido) {

        String sql = "SELECT * FROM pedido "
                + "WHERE id_pedido = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? convertir(rs) : null;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al buscar pedido", ex);
        }
    }

    @Override
    public List<Pedido> listar() {

        String sql = "SELECT * FROM pedido";

        List<Pedido> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultados.add(convertir(rs));
            }

            return resultados;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar pedidos", ex);
        }
    }

    @Override
    public List<Pedido> listarPorCliente(int idCliente) {

        String sql = "SELECT * FROM pedido "
                + "WHERE id_cliente = ?";

        List<Pedido> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    resultados.add(convertir(rs));
                }

                return resultados;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar pedidos por cliente", ex);
        }
    }

    @Override
    public List<Pedido> listarPorEstado(String estado) {

        String sql = "SELECT * FROM pedido "
                + "WHERE estado_pedido = ?";

        List<Pedido> resultados = new ArrayList<>();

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
                    "Error al listar pedidos por estado", ex);
        }
    }

    @Override
    public boolean actualizar(Pedido pedido) {

        String sql = "UPDATE pedido SET "
                + "id_cliente = ?, "
                + "id_usuario = ?, "
                + "id_mesa = ?, "
                + "id_reserva = ?, "
                + "tipo_pedido = ?, "
                + "estado_pedido = ?, "
                + "fecha_pedido = ? "
                + "WHERE id_pedido = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setObject(1, pedido.getIdCliente(), Types.INTEGER);
            ps.setObject(2, pedido.getIdUsuario(), Types.INTEGER);
            ps.setObject(3, pedido.getIdMesa(), Types.INTEGER);
            ps.setObject(4, pedido.getIdReserva(), Types.INTEGER);
            ps.setString(5, pedido.getTipoPedido());
            ps.setString(6, pedido.getEstado());
            ps.setObject(7, pedido.getFechaPedido(), Types.DATE);
            ps.setInt(8, pedido.getIdPedido());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al actualizar pedido", ex);
        }
    }

    @Override
    public boolean eliminar(int idPedido) {

        String sql = "DELETE FROM pedido "
                + "WHERE id_pedido = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al eliminar pedido", ex);
        }
    }
}
