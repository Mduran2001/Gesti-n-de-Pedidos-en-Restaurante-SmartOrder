/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ClientHandler;

import DaoImp.PedidoDaoImp;
import DaoImp.DetallePedidoDaoImp;
import DaoImp.ProductoDaoImp;

import Servicios.PedidoService;
import Servicios.DetallePedidoService;

import Model.Pedido;
import Model.DetallePedido;

import java.time.LocalDate;
import java.util.List;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

/**
 *
 * @author mario
 */
public class PedidoHandler {

    private final PedidoService pedidoService;
    private final DetallePedidoService detalleService;
    private final AutenticacionHandler autenticacion;

    public PedidoHandler(
            AutenticacionHandler autenticacion) {

        this.autenticacion = autenticacion;

        this.pedidoService = new PedidoService(
                new PedidoDaoImp());

        this.detalleService = new DetallePedidoService(
                new DetallePedidoDaoImp(),
                new PedidoDaoImp(),
                new ProductoDaoImp());
    }

    public String procesar(String comando, String[] partes) {

        if (!autenticacion.existeSesionActiva()) {
            return "Usuario no autenticado";
        }

        switch (comando) {

            case "REGISTRAR_PEDIDO":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero")) {
                    return "Permisos insuficientes";
                }

                validar(partes, 5);

                return resultado(pedidoService.registrarPedido(
                        construirPedido(partes, false)));

            case "BUSCAR_PEDIDO":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero",
                        "Cocinero", "Cajero")) {
                    return "Permisos insuficientes";
                }

                validar(partes, 2);

                Pedido pedido = pedidoService.buscarPedido(
                        Integer.parseInt(partes[1]));

                return pedido == null
                        ? "Pedido no encontrado"
                        : "OK" + convertirPedido(pedido);

            case "LISTAR_PEDIDOS":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero",
                        "Cocinero", "Cajero")) {
                    return "Permisos insuficientes";
                }

                validar(partes, 1);

                return convertirPedidos(
                        pedidoService.listarPedidos());

            case "LISTAR_PEDIDOS_CLIENTE":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero", "Cajero")) {
                    return "Permisos insuficientes";
                }

                validar(partes, 2);

                return convertirPedidos(
                        pedidoService.listarPedidosPorCliente(
                                Integer.parseInt(partes[1])));

            case "LISTAR_PEDIDOS_ESTADO":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero",
                        "Cocinero", "Cajero")) {
                    return "Permisos insuficientes";
                }

                validar(partes, 2);

                return convertirPedidos(
                        pedidoService.listarPedidosPorEstado(
                                decodificar(partes[1])));

            case "ACTUALIZAR_PEDIDO":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero")) {
                    return "Permisos insuficientes";
                }

                validar(partes, 6);

                return resultado(pedidoService.actualizarPedido(
                        construirPedido(partes, true)));

            case "CAMBIAR_ESTADO_PEDIDO":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero", "Cocinero")) {
                    return "Permisos insuficientes";
                }

                validar(partes, 3);

                return resultado(pedidoService.cambiarEstado(
                        Integer.parseInt(partes[1]),
                        decodificar(partes[2])));

            case "CANCELAR_PEDIDO":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero")) {
                    return "Permisos insuficientes";
                }

                validar(partes, 2);

                return resultado(pedidoService.cancelarPedido(
                        Integer.parseInt(partes[1])));

            case "ELIMINAR_PEDIDO":

                if (!autenticacion.esAdministrador()) {
                    return "Permisos insuficientes";
                }

                validar(partes, 2);

                return resultado(pedidoService.eliminarPedido(
                        Integer.parseInt(partes[1])));

            case "AGREGAR_DETALLE_PEDIDO":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero")) {
                    return "Permisos insuficientes";
                }

                validar(partes, 5);

                return resultado(detalleService.registrarDetalle(
                        construirDetalle(partes, false)));

            case "LISTAR_DETALLES_PEDIDO":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero",
                        "Cocinero", "Cajero")) {
                    return "Permisos insuficientes";
                }

                validar(partes, 2);

                return convertirDetalles(
                        detalleService.listarDetallesPorPedido(
                                Integer.parseInt(partes[1])));

            case "ACTUALIZAR_DETALLE_PEDIDO":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero")) {
                    return "Permisos insuficientes";
                }

                validar(partes, 6);

                return resultado(detalleService.actualizarDetalle(
                        construirDetalle(partes, true)));

            case "ELIMINAR_DETALLE_PEDIDO":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero")) {
                    return "Permisos insuficientes";
                }

                validar(partes, 2);

                return resultado(detalleService.eliminarDetalle(
                        Integer.parseInt(partes[1])));

            case "CALCULAR_SUBTOTAL_PEDIDO":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero", "Cajero")) {
                    return "Permisos insuficientes";
                }

                validar(partes, 2);

                return "OK" + detalleService.calcularSubtotal(
                        Integer.parseInt(partes[1]));

            default:
                return "Comando no reconocido";
        }
    }

    private Pedido construirPedido(
            String[] partes, boolean actualizar) {

        Pedido pedido;
        int posicion = 1;

        if (actualizar) {

            int idPedido = Integer.parseInt(
                    partes[posicion++]);

            pedido = pedidoService.buscarPedido(idPedido);

            if (pedido == null) {
                throw new IllegalArgumentException(
                        "Pedido no encontrado");
            }

        } else {

            pedido = new Pedido();

            pedido.setIdUsuario(
                    autenticacion.obtenerIdUsuario());

            pedido.setEstado("Pendiente");
            pedido.setFechaPedido(LocalDate.now());
        }

        pedido.setIdCliente(
                Integer.parseInt(partes[posicion++]));

        pedido.setIdMesa(
                enteroOpcional(partes[posicion++]));

        pedido.setIdReserva(
                enteroOpcional(partes[posicion++]));

        pedido.setTipoPedido(
                decodificar(partes[posicion]));

        return pedido;
    }

    private DetallePedido construirDetalle(
            String[] partes, boolean actualizar) {

        DetallePedido detalle = new DetallePedido();

        int posicion = 1;

        if (actualizar) {
            detalle.setIdDetallePedido(
                    Integer.parseInt(partes[posicion++]));
        }

        detalle.setIdPedido(
                Integer.parseInt(partes[posicion++]));

        detalle.setIdProducto(
                Integer.parseInt(partes[posicion++]));

        detalle.setCantidad(
                Integer.parseInt(partes[posicion++]));

        detalle.setObservaciones(
                decodificar(partes[posicion]));

        return detalle;
    }

    private String convertirPedido(Pedido pedido) {

        return pedido.getIdPedido() + " "
                + valor(pedido.getIdCliente()) + " "
                + valor(pedido.getIdUsuario()) + " "
                + valor(pedido.getIdMesa()) + " "
                + valor(pedido.getIdReserva()) + " "
                + codificar(pedido.getTipoPedido()) + " "
                + codificar(pedido.getEstado()) + " "
                + valor(pedido.getFechaPedido());
    }

    private String convertirDetalle(DetallePedido detalle) {

        return detalle.getIdDetallePedido() + " "
                + detalle.getIdPedido() + " "
                + detalle.getIdProducto() + " "
                + detalle.getCantidad() + " "
                + codificar(detalle.getObservaciones());
    }

    private String convertirPedidos(List<Pedido> pedidos) {

        StringBuilder respuesta = new StringBuilder("OK");

        for (Pedido pedido : pedidos) {

            if (respuesta.length() > 3) {
                respuesta.append(";");
            }

            respuesta.append(convertirPedido(pedido));
        }

        return respuesta.toString();
    }

    private String convertirDetalles(
            List<DetallePedido> detalles) {

        StringBuilder respuesta = new StringBuilder("OK");

        for (DetallePedido detalle : detalles) {

            if (respuesta.length() > 3) {
                respuesta.append(";");
            }

            respuesta.append(convertirDetalle(detalle));
        }

        return respuesta.toString();
    }

    private Integer enteroOpcional(String valor) {

        return valor.isBlank()
                ? null : Integer.valueOf(valor);
    }

    private String valor(Object dato) {

        return dato == null ? "" : dato.toString();
    }

    private String resultado(boolean exito) {

        return exito
                ? "Operacion realizada correctamente"
                : "No se pudo realizar la operacion";
    }

    private void validar(String[] partes, int cantidad) {

        if (partes.length != cantidad) {
            throw new IllegalArgumentException(
                    "Solicitud incorrecta");
        }
    }

    private String codificar(String valor) {

        return Base64.getEncoder().encodeToString(
                (valor == null ? "" : valor)
                        .getBytes(StandardCharsets.UTF_8));
    }

    private String decodificar(String valor) {

        return new String(
                Base64.getDecoder().decode(valor),
                StandardCharsets.UTF_8);
    }
}
