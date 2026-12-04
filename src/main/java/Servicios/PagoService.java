/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.PagoDao;
import Model.Pago;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author casti
 */
public class PagoService {

    private final PagoDao pagoDao;

    public PagoService(PagoDao pagoDao) {
        this.pagoDao = Objects.requireNonNull(pagoDao);
    }

    public boolean registrarPago(Pago pago) {

        validarPago(pago);

        if (pago.getFechaPago() == null) {

            pago.setFechaPago(LocalDateTime.now());
        }

        validarFecha(pago);

        return pagoDao.insertar(pago);
    }

    public Pago buscarPago(int idPago) {

        validarId(idPago);

        return pagoDao.buscarPorId(idPago);
    }

    public List<Pago> listarPagos() {

        return pagoDao.listar();
    }

    public List<Pago> listarPagosPorPedido(int idPedido) {

        validarId(idPedido);

        return pagoDao.listarPorPedido(idPedido);
    }

    public boolean actualizarPago(Pago pago) {

        validarPago(pago);
        validarId(pago.getIdPago());
        validarFecha(pago);

        return pagoDao.actualizar(pago);
    }

    public boolean eliminarPago(int idPago) {

        validarId(idPago);

        return pagoDao.eliminar(idPago);
    }

    public double calcularTotalPagado(int idPedido) {

        validarId(idPedido);

        return pagoDao.listarPorPedido(idPedido)
                .stream()
                .mapToDouble(Pago::getMonto)
                .sum();
    }

    private void validarPago(Pago pago) {

        if (pago == null) {

            throw new IllegalArgumentException(
                    "Pago no valido.");
        }

        if (pago.getIdPedido() == null
                || pago.getIdPedido() <= 0) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un pedido.");
        }

        if (!Double.isFinite(pago.getMonto())
                || pago.getMonto() <= 0) {

            throw new IllegalArgumentException(
                    "El monto del pago debe ser mayor que cero.");
        }

        if (pago.getMetodoPago() == null
                || pago.getMetodoPago().isBlank()) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un metodo de pago.");
        }

        pago.setMetodoPago(
                pago.getMetodoPago().trim());
    }

    private void validarFecha(Pago pago) {

        if (pago.getFechaPago() == null) {

            throw new IllegalArgumentException(
                    "La fecha del pago es obligatoria.");
        }

        if (pago.getFechaPago().isAfter(
                LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "La fecha del pago no puede ser futura.");
        }
    }

    private void validarId(int id) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "Identificador no valido.");
        }
    }
}
