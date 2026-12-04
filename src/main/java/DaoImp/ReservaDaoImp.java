/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DaoImp;

import Dao.ReservaDao;
import Model.Reserva;
import ConnectionDB.ConexionDB;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mario
 */
public class ReservaDaoImp implements ReservaDao {

    private Reserva convertir(ResultSet rs)
            throws SQLException {

        Reserva item = new Reserva();

        item.setIdReserva(rs.getInt("id_reserva"));

        item.setIdMesa(
                rs.getObject("id_mesa", Integer.class));

        item.setIdCliente(
                rs.getObject("id_cliente", Integer.class));

        item.setTipoPedido(rs.getString("tipo_pedido"));
        item.setEstadoPedido(rs.getString("estado_pedido"));

        item.setFechaReserva(
                rs.getObject("fecha_reserva",
                        LocalDateTime.class));

        item.setNumeroPersonas(
                rs.getInt("numero_personas"));

        return item;
    }

    @Override
    public boolean insertar(Reserva reserva) {

        String sql = "INSERT INTO reserva "
                + "(id_mesa, id_cliente, tipo_pedido, "
                + "estado_pedido, fecha_reserva, "
                + "numero_personas) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setObject(1, reserva.getIdMesa(), Types.INTEGER);
            ps.setObject(2, reserva.getIdCliente(), Types.INTEGER);
            ps.setString(3, reserva.getTipoPedido());
            ps.setString(4, reserva.getEstadoPedido());
            ps.setObject(5, reserva.getFechaReserva(),
                    Types.TIMESTAMP);
            ps.setInt(6, reserva.getNumeroPersonas());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al insertar reserva", ex);
        }
    }

    @Override
    public Reserva buscarPorId(int idReserva) {

        String sql = "SELECT * FROM reserva "
                + "WHERE id_reserva = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? convertir(rs) : null;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al buscar reserva", ex);
        }
    }

    @Override
    public List<Reserva> listar() {

        String sql = "SELECT * FROM reserva";

        List<Reserva> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultados.add(convertir(rs));
            }

            return resultados;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar reservas", ex);
        }
    }

    @Override
    public List<Reserva> listarPorCliente(int idCliente) {

        String sql = "SELECT * FROM reserva "
                + "WHERE id_cliente = ?";

        List<Reserva> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    resultados.add(convertir(rs));
                }
            }

            return resultados;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar reservas por cliente", ex);
        }
    }

    @Override
    public List<Reserva> listarPorMesa(int idMesa) {

        String sql = "SELECT * FROM reserva "
                + "WHERE id_mesa = ?";

        List<Reserva> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idMesa);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    resultados.add(convertir(rs));
                }
            }

            return resultados;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar reservas por mesa", ex);
        }
    }

    @Override
    public boolean actualizar(Reserva reserva) {

        String sql = "UPDATE reserva SET "
                + "id_mesa = ?, "
                + "id_cliente = ?, "
                + "tipo_pedido = ?, "
                + "estado_pedido = ?, "
                + "fecha_reserva = ?, "
                + "numero_personas = ? "
                + "WHERE id_reserva = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setObject(1, reserva.getIdMesa(), Types.INTEGER);
            ps.setObject(2, reserva.getIdCliente(), Types.INTEGER);
            ps.setString(3, reserva.getTipoPedido());
            ps.setString(4, reserva.getEstadoPedido());
            ps.setObject(5, reserva.getFechaReserva(),
                    Types.TIMESTAMP);
            ps.setInt(6, reserva.getNumeroPersonas());
            ps.setInt(7, reserva.getIdReserva());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al actualizar reserva", ex);
        }
    }

    @Override
    public boolean eliminar(int idReserva) {

        String sql = "DELETE FROM reserva "
                + "WHERE id_reserva = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al eliminar reserva", ex);
        }
    }
}
