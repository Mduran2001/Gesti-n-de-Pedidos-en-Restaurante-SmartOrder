/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DaoImp;

import Dao.ClienteDao;
import Model.Cliente;
import ConnectionDB.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mario
 */
public class ClienteDaoImp implements ClienteDao {

    private Cliente convertir(ResultSet rs)
            throws SQLException {

        Cliente item = new Cliente();

        item.setIdCliente(rs.getInt("id_cliente"));
        item.setNombreCliente(rs.getString("nombre_cliente"));
        item.setTelefonoCliente(rs.getString("telefono_cliente"));
        item.setCorreoCliente(rs.getString("correo_cliente"));
        item.setDescripcionCliente(rs.getString("descipcion_cliente"));

        return item;
    }

    @Override
    public boolean insertar(Cliente cliente) {

        String sql = "INSERT INTO cliente "
                + "(nombre_cliente, telefono_cliente, "
                + "correo_cliente, descipcion_cliente) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombreCliente());
            ps.setString(2, cliente.getTelefonoCliente());
            ps.setString(3, cliente.getCorreoCliente());
            ps.setString(4, cliente.getDescripcionCliente());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al insertar cliente", ex);
        }
    }

    @Override
    public Cliente buscarPorId(int idCliente) {

        String sql = "SELECT * FROM cliente "
                + "WHERE id_cliente = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? convertir(rs) : null;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al buscar cliente por ID", ex);
        }
    }

    @Override
    public Cliente buscarPorCorreo(String correo) {

        String sql = "SELECT * FROM cliente "
                + "WHERE correo_cliente = ? "
                + "ORDER BY id_cliente LIMIT 1";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, correo);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() ? convertir(rs) : null;
            }

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al buscar cliente por correo", ex);
        }
    }

    @Override
    public List<Cliente> listar() {

        String sql = "SELECT * FROM cliente";

        List<Cliente> resultados = new ArrayList<>();

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultados.add(convertir(rs));
            }

            return resultados;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al listar clientes", ex);
        }
    }

    @Override
    public boolean actualizar(Cliente cliente) {

        String sql = "UPDATE cliente SET "
                + "nombre_cliente = ?, "
                + "telefono_cliente = ?, "
                + "correo_cliente = ?, "
                + "descipcion_cliente = ? "
                + "WHERE id_cliente = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombreCliente());
            ps.setString(2, cliente.getTelefonoCliente());
            ps.setString(3, cliente.getCorreoCliente());
            ps.setString(4, cliente.getDescripcionCliente());
            ps.setInt(5, cliente.getIdCliente());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al actualizar cliente", ex);
        }
    }

    @Override
    public boolean eliminar(int idCliente) {

        String sql = "DELETE FROM cliente "
                + "WHERE id_cliente = ?";

        try (Connection cn = ConexionDB.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Error al eliminar cliente", ex);
        }
    }
}
