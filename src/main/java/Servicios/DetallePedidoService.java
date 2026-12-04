/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.DetallePedidoDao;
import Dao.PedidoDao;
import Dao.ProductoDao;

import Model.DetallePedido;
import Model.Pedido;
import Model.Producto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author mario
 */
public class DetallePedidoService {

    private final DetallePedidoDao detallePedidoDao;
    private final PedidoDao pedidoDao;
    private final ProductoDao productoDao;

    public DetallePedidoService(
            DetallePedidoDao detallePedidoDao,
            PedidoDao pedidoDao,
            ProductoDao productoDao) {

        this.detallePedidoDao
                = Objects.requireNonNull(detallePedidoDao);

        this.pedidoDao
                = Objects.requireNonNull(pedidoDao);

        this.productoDao
                = Objects.requireNonNull(productoDao);
    }

    public boolean registrarDetalle(DetallePedido detalle) {

        validarDetalle(detalle);

        return detallePedidoDao.insertar(detalle);
    }

    public DetallePedido buscarDetalle(int idDetalle) {

        validarId(idDetalle);

        return detallePedidoDao.buscarPorId(idDetalle);
    }

    public List<DetallePedido> listarDetalles() {

        return detallePedidoDao.listar();
    }

    public List<DetallePedido> listarDetallesPorPedido(
            int idPedido) {

        validarId(idPedido);

        return detallePedidoDao.listarPorPedido(idPedido);
    }

    public boolean actualizarDetalle(DetallePedido detalle) {

        validarDetalle(detalle);
        validarId(detalle.getIdDetallePedido());

        return detallePedidoDao.actualizar(detalle);
    }

    public boolean eliminarDetalle(int idDetalle) {

        validarId(idDetalle);

        return detallePedidoDao.eliminar(idDetalle);
    }

    public double calcularSubtotal(int idPedido) {

        validarId(idPedido);

        if (pedidoDao.buscarPorId(idPedido) == null) {

            throw new IllegalArgumentException(
                    "El pedido no existe.");
        }

        BigDecimal subtotal = BigDecimal.ZERO;

        List<DetallePedido> detalles
                = detallePedidoDao.listarPorPedido(idPedido);

        for (DetallePedido detalle : detalles) {

            Producto producto = productoDao.buscarPorId(
                    detalle.getIdProducto());

            if (producto == null) {

                throw new IllegalStateException(
                        "No se encontro el producto.");
            }

            BigDecimal precio
                    = BigDecimal.valueOf(producto.getPrecio());

            BigDecimal cantidad
                    = BigDecimal.valueOf(detalle.getCantidad());

            subtotal = subtotal.add(
                    precio.multiply(cantidad));
        }

        return subtotal.doubleValue();
    }

    private void validarDetalle(DetallePedido detalle) {

        if (detalle == null) {

            throw new IllegalArgumentException(
                    "Detalle de pedido no valido.");
        }

        validarId(detalle.getIdPedido());
        validarId(detalle.getIdProducto());

        if (detalle.getCantidad() <= 0) {

            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero.");
        }

        Pedido pedido = pedidoDao.buscarPorId(
                detalle.getIdPedido());

        if (pedido == null) {

            throw new IllegalArgumentException(
                    "El pedido no existe.");
        }

        if ("Cancelado".equalsIgnoreCase(pedido.getEstado())
                || "Entregado".equalsIgnoreCase(
                        pedido.getEstado())) {

            throw new IllegalArgumentException(
                    "El pedido ya no admite modificaciones.");
        }

        Producto producto = productoDao.buscarPorId(
                detalle.getIdProducto());

        if (producto == null) {

            throw new IllegalArgumentException(
                    "El producto no existe.");
        }

        if (!Boolean.TRUE.equals(
                producto.getDisponibilidad())) {

            throw new IllegalArgumentException(
                    "El producto no esta disponible.");
        }
    }

    private void validarId(int id) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "Identificador no valido.");
        }
    }
}
