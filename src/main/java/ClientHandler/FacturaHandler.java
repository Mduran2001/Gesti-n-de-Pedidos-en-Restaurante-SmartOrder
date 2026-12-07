/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ClientHandler;

import DaoImp.DetallePedidoDaoImp;
import DaoImp.FacturaDaoImp;
import DaoImp.PagoDaoImp;
import DaoImp.PedidoDaoImp;
import DaoImp.ProductoDaoImp;

import Model.Factura;
import Model.Pago;

import Servicios.DetallePedidoService;
import Servicios.FacturaService;
import Servicios.PagoService;
import Servicios.PedidoService;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

/**
 *
 * @author mario
 */
public class FacturaHandler {

    private static final double TASA_IMPUESTO = 0.13;

    private final FacturaService facturaService;
    private final PagoService pagoService;
    private final DetallePedidoService detalleService;
    private final PedidoService pedidoService;
    private final AutenticacionHandler autenticacion;

    public FacturaHandler(AutenticacionHandler autenticacion) {

        this.autenticacion = autenticacion;

        this.facturaService = new FacturaService(
                new FacturaDaoImp(),
                new PagoDaoImp()
        );

        this.pagoService = new PagoService(
                new PagoDaoImp()
        );

        this.detalleService = new DetallePedidoService(
                new DetallePedidoDaoImp(),
                new PedidoDaoImp(),
                new ProductoDaoImp()
        );

        this.pedidoService = new PedidoService(
                new PedidoDaoImp()
        );
    }

    public String procesar(String comando, String[] partes) {

        if (!autenticacion.existeSesionActiva()) {
            return "Usuario no encontrado";
        }

        if (!autenticacion.tieneRol("Administrador", "Cajero")) {
            return "No tienes los permisos necesarios";
        }

        switch (comando) {

            case "REGISTRAR_FACTURA":

                validar(partes, 3);

                return registrarFactura(
                        Integer.parseInt(partes[1]),
                        Integer.parseInt(partes[2])
                );

            case "BUSCAR_FACTURA":

                validar(partes, 2);

                return respuestaFactura(
                        facturaService.buscarFactura(
                                Integer.parseInt(partes[1])
                        )
                );

            case "BUSCAR_FACTURA_PEDIDO":

                validar(partes, 2);

                return respuestaFactura(
                        facturaService.buscarPorPedido(
                                Integer.parseInt(partes[1])
                        )
                );

            case "LISTAR_FACTURAS":

                validar(partes, 1);

                return convertirFacturas(
                        facturaService.listarFacturas()
                );

            case "ELIMINAR_FACTURA":

                if (!autenticacion.esAdministrador()) {
                    return "No tienes los permisos necesarios";
                }

                validar(partes, 2);

                return resultado(
                        facturaService.eliminarFactura(
                                Integer.parseInt(partes[1])
                        )
                );

            case "REGISTRAR_PAGO":

                validar(partes, 4);

                return registrarPago(
                        Integer.parseInt(partes[1]),
                        decodificar(partes[2]),
                        Double.parseDouble(partes[3])
                );

            case "BUSCAR_PAGO":

                validar(partes, 2);

                Pago pago = pagoService.buscarPago(
                        Integer.parseInt(partes[1])
                );

                return pago == null
                        ? "Pago no encontrado"
                        : "OK" + convertirPago(pago);

            case "LISTAR_PAGOS":

                validar(partes, 1);

                return convertirPagos(
                        pagoService.listarPagos()
                );

            case "LISTAR_PAGOS_PEDIDO":

                validar(partes, 2);

                return convertirPagos(
                        pagoService.listarPagosPorPedido(
                                Integer.parseInt(partes[1])
                        )
                );

            case "CALCULAR_TOTAL_PAGADO":

                validar(partes, 2);

                return "OK" + pagoService.calcularTotalPagado(
                        Integer.parseInt(partes[1])
                );

            case "CALCULAR_TOTAL_FACTURA":

                validar(partes, 2);

                return "OK" + calcularTotal(
                        Integer.parseInt(partes[1])
                );

            default:
                return "Comando erroneo";
        }
    }

    private String registrarFactura(int idPedido, int idPago) {

        if (pedidoService.buscarPedido(idPedido) == null) {
            return "Pedido no encontrado";
        }

        Pago pago = pagoService.buscarPago(idPago);

        if (pago == null
                || pago.getIdPedido() == null
                || pago.getIdPedido() != idPedido) {

            return "El pago no corresponde al pedido";
        }

        if (facturaService.buscarPorPedido(idPedido) != null) {
            return "El pedido ya tiene factura";
        }

        double subtotal = obtenerSubtotal(idPedido);

        double impuestos = facturaService.calcularImpuestos(
                subtotal,
                TASA_IMPUESTO
        );

        double total = facturaService.calcularTotal(
                subtotal,
                impuestos
        );

        Factura factura = new Factura();

        factura.setIdPedido(idPedido);
        factura.setIdPago(idPago);
        factura.setSubtotal(subtotal);
        factura.setImpuestos(impuestos);
        factura.setTotal(total);
        factura.setFechaEmision(LocalDateTime.now());

        return resultado(
                facturaService.registrarFactura(factura)
        );
    }

    private String registrarPago(
            int idPedido,
            String metodoPago,
            double monto) {

        if (pedidoService.buscarPedido(idPedido) == null) {
            return "Pedido no encontrado";
        }

        if (!Double.isFinite(monto) || monto <= 0) {
            return "Monto no valido";
        }

        if (facturaService.buscarPorPedido(idPedido) != null) {
            return "El pedido ya fue facturado";
        }

        Pago pago = new Pago();

        pago.setIdPedido(idPedido);
        pago.setMetodoPago(metodoPago);
        pago.setMonto(monto);
        pago.setFechaPago(LocalDateTime.now());

        return resultado(
                pagoService.registrarPago(pago)
        );
    }

    private double obtenerSubtotal(int idPedido) {

        if (pedidoService.buscarPedido(idPedido) == null) {
            throw new IllegalArgumentException(
                    "Pedido no encontrado"
            );
        }

        return Double.parseDouble(
                String.valueOf(
                        detalleService.calcularSubtotal(idPedido)
                )
        );
    }

    private double calcularTotal(int idPedido) {

        double subtotal = obtenerSubtotal(idPedido);

        double impuestos = facturaService.calcularImpuestos(
                subtotal,
                TASA_IMPUESTO
        );

        return facturaService.calcularTotal(
                subtotal,
                impuestos
        );
    }

    private String respuestaFactura(Factura factura) {

        return factura == null
                ? "Factura no encontrada"
                : "OK" + convertirFactura(factura);
    }

    private String convertirFactura(Factura factura) {

        return factura.getIdFactura() + " "
                + factura.getIdPago() + " "
                + factura.getIdPedido() + " "
                + factura.getSubtotal() + " "
                + factura.getImpuestos() + " "
                + factura.getTotal() + " "
                + valor(factura.getFechaEmision());
    }

    private String convertirPago(Pago pago) {

        return pago.getIdPago() + " "
                + valor(pago.getIdPedido()) + " "
                + codificar(pago.getMetodoPago()) + " "
                + pago.getMonto() + " "
                + valor(pago.getFechaPago());
    }

    private String convertirFacturas(List<Factura> facturas) {

        StringBuilder respuesta = new StringBuilder("OK");

        for (Factura factura : facturas) {

            if (respuesta.length() > 3) {
                respuesta.append(";");
            }

            respuesta.append(convertirFactura(factura));
        }

        return respuesta.toString();
    }

    private String convertirPagos(List<Pago> pagos) {

        StringBuilder respuesta = new StringBuilder("OK");

        for (Pago pago : pagos) {

            if (respuesta.length() > 3) {
                respuesta.append(";");
            }

            respuesta.append(convertirPago(pago));
        }

        return respuesta.toString();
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
                    "Solicitud incorrecta"
            );
        }
    }

    private String codificar(String valor) {

        return Base64.getEncoder().encodeToString(
                (valor == null ? "" : valor)
                        .getBytes(StandardCharsets.UTF_8)
        );
    }

    private String decodificar(String valor) {

        return new String(
                Base64.getDecoder().decode(valor),
                StandardCharsets.UTF_8
        );
    }
}