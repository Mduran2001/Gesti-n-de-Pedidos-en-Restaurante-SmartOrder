/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Sockets.ClienteSocket;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;

/**
 *
 * @author mario
 */
public class PedidoController {

    private final ClienteSocket cliente;

    public PedidoController(ClienteSocket cliente) {

        this.cliente = Objects.requireNonNull(cliente);
    }

    public String registrarPedido(
            int idCliente,
            Integer idMesa,
            Integer idReserva,
            String tipoPedido) throws IOException {

        validarPedido(
                idCliente, idMesa, idReserva, tipoPedido);

        String solicitud = "REGISTRAR_PEDIDO "
                + idCliente + " "
                + valorOpcional(idMesa) + " "
                + valorOpcional(idReserva) + " "
                + codificar(tipoPedido.trim());

        return cliente.enviar(solicitud);
    }

    public String buscarPedido(int idPedido)
            throws IOException {

        validarId(idPedido);

        return cliente.enviar(
                "BUSCAR_PEDIDO " + idPedido);
    }

    public String listarPedidos() throws IOException {

        return cliente.enviar("LISTAR_PEDIDOS");
    }

    public String listarPedidosPorCliente(
            int idCliente) throws IOException {

        validarId(idCliente);

        return cliente.enviar(
                "LISTAR_PEDIDOS_CLIENTE " + idCliente);
    }

    public String listarPedidosPorEstado(
            String estado) throws IOException {

        validarEstado(estado);

        return cliente.enviar(
                "LISTAR_PEDIDOS_ESTADO "
                + codificar(estado.trim()));
    }

    public String actualizarPedido(
            int idPedido,
            int idCliente,
            Integer idMesa,
            Integer idReserva,
            String tipoPedido) throws IOException {

        validarId(idPedido);

        validarPedido(
                idCliente, idMesa, idReserva, tipoPedido);

        String solicitud = "ACTUALIZAR_PEDIDO "
                + idPedido + " "
                + idCliente + " "
                + valorOpcional(idMesa) + " "
                + valorOpcional(idReserva) + " "
                + codificar(tipoPedido.trim());

        return cliente.enviar(solicitud);
    }

    public String cambiarEstado(
            int idPedido,
            String estado) throws IOException {

        validarId(idPedido);

        validarEstado(estado);

        String solicitud = "CAMBIAR_ESTADO_PEDIDO "
                + idPedido + " "
                + codificar(estado.trim());

        return cliente.enviar(solicitud);
    }

    public String cancelarPedido(int idPedido)
            throws IOException {

        validarId(idPedido);

        return cliente.enviar(
                "CANCELAR_PEDIDO " + idPedido);
    }

    public String eliminarPedido(int idPedido)
            throws IOException {

        validarId(idPedido);

        return cliente.enviar(
                "ELIMINAR_PEDIDO " + idPedido);
    }

    public String agregarDetalle(
            int idPedido,
            int idProducto,
            int cantidad,
            String observaciones) throws IOException {

        validarId(idPedido);

        validarId(idProducto);

        if (cantidad <= 0) {

            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero.");
        }

        String solicitud = "AGREGAR_DETALLE_PEDIDO "
                + idPedido + " "
                + idProducto + " "
                + cantidad + " "
                + codificar(observaciones);

        return cliente.enviar(solicitud);
    }

    public String listarDetallesPedido(int idPedido)
            throws IOException {

        validarId(idPedido);

        return cliente.enviar(
                "LISTAR_DETALLES_PEDIDO " + idPedido);
    }

    public String actualizarDetalle(
            int idDetallePedido,
            int idPedido,
            int idProducto,
            int cantidad,
            String observaciones) throws IOException {

        validarId(idDetallePedido);

        validarId(idPedido);

        validarId(idProducto);

        if (cantidad <= 0) {

            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero.");
        }

        String solicitud = "ACTUALIZAR_DETALLE_PEDIDO "
                + idDetallePedido + " "
                + idPedido + " "
                + idProducto + " "
                + cantidad + " "
                + codificar(observaciones);

        return cliente.enviar(solicitud);
    }

    public String eliminarDetalle(int idDetallePedido)
            throws IOException {

        validarId(idDetallePedido);

        return cliente.enviar(
                "ELIMINAR_DETALLE_PEDIDO "
                + idDetallePedido);
    }

    public String calcularSubtotal(int idPedido)
            throws IOException {

        validarId(idPedido);

        return cliente.enviar(
                "CALCULAR_SUBTOTAL_PEDIDO " + idPedido);
    }

    private void validarPedido(
            int idCliente,
            Integer idMesa,
            Integer idReserva,
            String tipoPedido) {

        validarId(idCliente);

        if (idMesa != null) {

            validarId(idMesa);
        }

        if (idReserva != null) {

            validarId(idReserva);
        }

        if (tipoPedido == null || tipoPedido.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe seleccionar el tipo de pedido.");
        }
    }

    private void validarId(int id) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "Identificador no valido.");
        }
    }

    private void validarEstado(String estado) {

        if (estado == null || estado.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un estado.");
        }
    }

    private String valorOpcional(Integer valor) {

        return valor == null ? "" : valor.toString();
    }

    private String codificar(String valor) {

        if (valor == null) {

            valor = "";
        }

        return Base64.getEncoder().encodeToString(
                valor.getBytes(StandardCharsets.UTF_8));
    }
}
