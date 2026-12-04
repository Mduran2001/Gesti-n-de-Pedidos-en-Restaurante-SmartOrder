/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.PedidoDao;
import Model.Pedido;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author casti
 */
public class PedidoService {

    private final PedidoDao pedidoDao;

    public PedidoService(PedidoDao pedidoDao) {
        this.pedidoDao = Objects.requireNonNull(pedidoDao);
    }

    public boolean registrarPedido(Pedido pedido) {

        validarPedido(pedido);

        if (pedido.getFechaPedido() == null) {

            pedido.setFechaPedido(LocalDate.now());
        }

        validarFecha(pedido);

        return pedidoDao.insertar(pedido);
    }

    public Pedido buscarPedido(int idPedido) {

        validarId(idPedido);

        return pedidoDao.buscarPorId(idPedido);
    }

    public List<Pedido> listarPedidos() {

        return pedidoDao.listar();
    }

    public List<Pedido> listarPedidosPorCliente(
            int idCliente) {

        validarId(idCliente);

        return pedidoDao.listarPorCliente(idCliente);
    }

    public List<Pedido> listarPedidosPorEstado(
            String estado) {

        validarEstado(estado);

        return pedidoDao.listarPorEstado(estado.trim());
    }

    public boolean actualizarPedido(Pedido pedido) {

        validarPedido(pedido);
        validarId(pedido.getIdPedido());
        validarFecha(pedido);

        return pedidoDao.actualizar(pedido);
    }

    public boolean cambiarEstado(
            int idPedido, String estado) {

        validarId(idPedido);
        validarEstado(estado);

        Pedido pedido = pedidoDao.buscarPorId(idPedido);

        if (pedido == null) {
            return false;
        }

        pedido.setEstado(estado.trim());

        return pedidoDao.actualizar(pedido);
    }

    public boolean cancelarPedido(int idPedido) {

        return cambiarEstado(idPedido, "Cancelado");
    }

    public boolean eliminarPedido(int idPedido) {

        validarId(idPedido);

        return pedidoDao.eliminar(idPedido);
    }

    private void validarPedido(Pedido pedido) {

        if (pedido == null) {

            throw new IllegalArgumentException(
                    "Pedido no valido.");
        }

        if (pedido.getIdCliente() == null
                || pedido.getIdCliente() <= 0) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un cliente.");
        }

        if (pedido.getIdUsuario() == null
                || pedido.getIdUsuario() <= 0) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un usuario.");
        }

        if (pedido.getIdMesa() != null
                && pedido.getIdMesa() <= 0) {

            throw new IllegalArgumentException(
                    "ID de mesa no valido.");
        }

        if (pedido.getIdReserva() != null
                && pedido.getIdReserva() <= 0) {

            throw new IllegalArgumentException(
                    "ID de reserva no valido.");
        }

        if (pedido.getTipoPedido() == null
                || pedido.getTipoPedido().isBlank()) {

            throw new IllegalArgumentException(
                    "Debe indicar el tipo de pedido.");
        }

        validarEstado(pedido.getEstado());

        pedido.setTipoPedido(
                pedido.getTipoPedido().trim());

        pedido.setEstado(
                pedido.getEstado().trim());
    }

    private void validarFecha(Pedido pedido) {

        if (pedido.getFechaPedido() == null) {

            throw new IllegalArgumentException(
                    "La fecha del pedido es obligatoria.");
        }

        if (pedido.getFechaPedido().isAfter(
                LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La fecha del pedido no puede ser futura.");
        }
    }

    private void validarEstado(String estado) {

        if (estado == null || estado.isBlank()) {

            throw new IllegalArgumentException(
                    "El estado del pedido es obligatorio.");
        }
    }

    private void validarId(int id) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "Identificador no valido.");
        }
    }
}
