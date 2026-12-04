/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.FacturaDao;
import Dao.PagoDao;

import Model.Factura;
import Model.Pago;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author casti
 */
public class FacturaService {

    private final FacturaDao facturaDao;
    private final PagoDao pagoDao;

    public FacturaService(
            FacturaDao facturaDao,
            PagoDao pagoDao) {

        this.facturaDao
                = Objects.requireNonNull(facturaDao);

        this.pagoDao
                = Objects.requireNonNull(pagoDao);
    }

    public boolean registrarFactura(Factura factura) {

        validarFactura(factura);

        if (factura.getFechaEmision() == null) {

            factura.setFechaEmision(LocalDateTime.now());
        }

        validarFecha(factura);

        Factura existente = facturaDao.buscarPorPedido(
                factura.getIdPedido());

        if (existente != null) {

            throw new IllegalArgumentException(
                    "El pedido ya tiene una factura.");
        }

        return facturaDao.insertar(factura);
    }

    public Factura buscarFactura(int idFactura) {

        validarId(idFactura);

        return facturaDao.buscarPorId(idFactura);
    }

    public List<Factura> listarFacturas() {

        return facturaDao.listar();
    }

    public Factura buscarPorPedido(int idPedido) {

        validarId(idPedido);

        return facturaDao.buscarPorPedido(idPedido);
    }

    public boolean actualizarFactura(Factura factura) {

        validarFactura(factura);
        validarId(factura.getIdFactura());
        validarFecha(factura);

        Factura existente = facturaDao.buscarPorPedido(
                factura.getIdPedido());

        if (existente != null
                && existente.getIdFactura()
                != factura.getIdFactura()) {

            throw new IllegalArgumentException(
                    "El pedido ya tiene otra factura.");
        }

        return facturaDao.actualizar(factura);
    }

    public boolean eliminarFactura(int idFactura) {

        validarId(idFactura);

        return facturaDao.eliminar(idFactura);
    }

    public double calcularImpuestos(
            double subtotal, double tasaImpuesto) {

        if (!Double.isFinite(subtotal)
                || !Double.isFinite(tasaImpuesto)
                || subtotal < 0
                || tasaImpuesto < 0) {

            throw new IllegalArgumentException(
                    "Valores de impuesto no validos.");
        }

        return BigDecimal.valueOf(subtotal)
                .multiply(BigDecimal.valueOf(tasaImpuesto))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public double calcularTotal(
            double subtotal, double impuestos) {

        if (!Double.isFinite(subtotal)
                || !Double.isFinite(impuestos)
                || subtotal < 0
                || impuestos < 0) {

            throw new IllegalArgumentException(
                    "Valores de factura no validos.");
        }

        return BigDecimal.valueOf(subtotal)
                .add(BigDecimal.valueOf(impuestos))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private void validarFactura(Factura factura) {

        if (factura == null) {

            throw new IllegalArgumentException(
                    "Factura no valida.");
        }

        validarId(factura.getIdPedido());
        validarId(factura.getIdPago());

        double totalCalculado = calcularTotal(
                factura.getSubtotal(),
                factura.getImpuestos());

        if (!Double.isFinite(factura.getTotal())
                || factura.getTotal() < 0) {

            throw new IllegalArgumentException(
                    "El total de la factura no es valido.");
        }

        if (Math.abs(totalCalculado
                - factura.getTotal()) > 0.001) {

            throw new IllegalArgumentException(
                    "El total no coincide con el subtotal "
                    + "y los impuestos.");
        }

        Pago pago = pagoDao.buscarPorId(
                factura.getIdPago());

        if (pago == null) {

            throw new IllegalArgumentException(
                    "El pago no existe.");
        }

        if (!Objects.equals(
                pago.getIdPedido(),
                factura.getIdPedido())) {

            throw new IllegalArgumentException(
                    "El pago no corresponde al pedido.");
        }

        BigDecimal totalPagado = BigDecimal.ZERO;

        for (Pago item : pagoDao.listarPorPedido(
                factura.getIdPedido())) {

            totalPagado = totalPagado.add(
                    BigDecimal.valueOf(item.getMonto()));
        }

        if (totalPagado.compareTo(
                BigDecimal.valueOf(totalCalculado)) < 0) {

            throw new IllegalArgumentException(
                    "El pedido tiene un saldo pendiente.");
        }
    }

    private void validarFecha(Factura factura) {

        if (factura.getFechaEmision() == null) {

            throw new IllegalArgumentException(
                    "La fecha de emision es obligatoria.");
        }

        if (factura.getFechaEmision().isAfter(
                LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "La fecha de emision no puede ser futura.");
        }
    }

    private void validarId(int id) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "Identificador no valido.");
        }
    }
}
