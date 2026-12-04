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
public class FacturaController {

    private final ClienteSocket cliente;

    public FacturaController(ClienteSocket cliente) {

        this.cliente = Objects.requireNonNull(cliente);
    }

    public String registrarFactura(
            int idPedido,
            int idPago) throws IOException {

        validarId(idPedido);
        validarId(idPago);

        String solicitud = "REGISTRAR_FACTURA "
                + idPedido + " "
                + idPago;

        return cliente.enviar(solicitud);
    }

    public String buscarFactura(int idFactura)
            throws IOException {

        validarId(idFactura);

        return cliente.enviar(
                "BUSCAR_FACTURA " + idFactura);
    }

    public String buscarFacturaPorPedido(int idPedido)
            throws IOException {

        validarId(idPedido);

        return cliente.enviar(
                "BUSCAR_FACTURA_PEDIDO " + idPedido);
    }

    public String listarFacturas() throws IOException {

        return cliente.enviar("LISTAR_FACTURAS");
    }

    public String eliminarFactura(int idFactura)
            throws IOException {

        validarId(idFactura);

        return cliente.enviar(
                "ELIMINAR_FACTURA " + idFactura);
    }

    public String registrarPago(
            int idPedido,
            String metodoPago,
            double monto) throws IOException {

        validarId(idPedido);

        validarPago(metodoPago, monto);

        String solicitud = "REGISTRAR_PAGO "
                + idPedido + " "
                + codificar(metodoPago.trim()) + " "
                + monto;

        return cliente.enviar(solicitud);
    }

    public String buscarPago(int idPago)
            throws IOException {

        validarId(idPago);

        return cliente.enviar(
                "BUSCAR_PAGO " + idPago);
    }

    public String listarPagos() throws IOException {

        return cliente.enviar("LISTAR_PAGOS");
    }

    public String listarPagosPorPedido(int idPedido)
            throws IOException {

        validarId(idPedido);

        return cliente.enviar(
                "LISTAR_PAGOS_PEDIDO " + idPedido);
    }

    public String calcularTotalPagado(int idPedido)
            throws IOException {

        validarId(idPedido);

        return cliente.enviar(
                "CALCULAR_TOTAL_PAGADO " + idPedido);
    }

    public String calcularSubtotal(int idPedido)
            throws IOException {

        validarId(idPedido);

        return cliente.enviar(
                "CALCULAR_SUBTOTAL_PEDIDO " + idPedido);
    }

    public String calcularTotalFactura(int idPedido)
            throws IOException {

        validarId(idPedido);

        return cliente.enviar(
                "CALCULAR_TOTAL_FACTURA " + idPedido);
    }

    private void validarId(int id) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "Identificador no valido.");
        }
    }

    private void validarPago(
            String metodoPago,
            double monto) {

        if (metodoPago == null
                || metodoPago.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un metodo de pago.");
        }

        if (!Double.isFinite(monto) || monto <= 0) {

            throw new IllegalArgumentException(
                    "El monto debe ser mayor a cero.");
        }
    }

    private String codificar(String valor) {

        if (valor == null) {

            valor = "";
        }

        return Base64.getEncoder().encodeToString(
                valor.getBytes(StandardCharsets.UTF_8));
    }
}
