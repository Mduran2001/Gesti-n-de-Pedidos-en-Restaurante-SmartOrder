/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.CocinaDao;
import Dao.PedidoDao;
import Dao.DetallePedidoDao;

import Model.Cocina;
import Model.Pedido;
import Model.DetallePedido;

import java.util.List;
import java.util.Objects;

/**
 *
 * @author mario
 */
public class CocinaService {

    private final CocinaDao cocinaDao;
    private final PedidoDao pedidoDao;
    private final DetallePedidoDao detallePedidoDao;

    public CocinaService(
            CocinaDao cocinaDao,
            PedidoDao pedidoDao,
            DetallePedidoDao detallePedidoDao) {

        this.cocinaDao
                = Objects.requireNonNull(cocinaDao);

        this.pedidoDao
                = Objects.requireNonNull(pedidoDao);

        this.detallePedidoDao
                = Objects.requireNonNull(detallePedidoDao);
    }

    public boolean registrarCocina(Cocina cocina) {

        validarCocina(cocina);

        return cocinaDao.insertar(cocina);
    }

    public Cocina buscarCocina(int idCocina) {

        validarId(idCocina);

        return cocinaDao.buscarPorId(idCocina);
    }

    public List<Cocina> listarCocinas() {

        return cocinaDao.listar();
    }

    public List<Cocina> listarCocinasPorEstado(
            String estado) {

        validarEstado(estado);

        return cocinaDao.listarPorEstado(estado.trim());
    }

    public boolean actualizarCocina(Cocina cocina) {

        validarCocina(cocina);
        validarId(cocina.getIdCocina());

        return cocinaDao.actualizar(cocina);
    }

    public boolean eliminarCocina(int idCocina) {

        validarId(idCocina);

        return cocinaDao.eliminar(idCocina);
    }

    public List<Pedido> listarPedidosPendientes() {

        return pedidoDao.listarPorEstado("Pendiente");
    }

    public List<Pedido> listarPedidosEnPreparacion() {

        return pedidoDao.listarPorEstado(
                "En preparacion");
    }

    public List<Pedido> listarPedidosListos() {

        return pedidoDao.listarPorEstado("Listo");
    }

    public List<DetallePedido> listarDetallesPedido(
            int idPedido) {

        validarId(idPedido);

        return detallePedidoDao.listarPorPedido(idPedido);
    }

    public boolean iniciarPreparacion(int idPedido) {

        return cambiarEstadoPedido(
                idPedido,
                "Pendiente",
                "En preparacion");
    }

    public boolean marcarPedidoListo(int idPedido) {

        return cambiarEstadoPedido(
                idPedido,
                "En preparacion",
                "Listo");
    }

    public boolean marcarPedidoEntregado(int idPedido) {

        return cambiarEstadoPedido(
                idPedido,
                "Listo",
                "Entregado");
    }

    private boolean cambiarEstadoPedido(
            int idPedido,
            String estadoEsperado,
            String nuevoEstado) {

        validarId(idPedido);

        Pedido pedido = pedidoDao.buscarPorId(idPedido);

        if (pedido == null) {
            return false;
        }

        if (!estadoEsperado.equalsIgnoreCase(
                pedido.getEstado())) {

            throw new IllegalArgumentException(
                    "El pedido no se encuentra en el estado "
                    + estadoEsperado);
        }

        pedido.setEstado(nuevoEstado);

        return pedidoDao.actualizar(pedido);
    }

    private void validarCocina(Cocina cocina) {

        if (cocina == null) {

            throw new IllegalArgumentException(
                    "Cocina no valida.");
        }

        if (cocina.getNombre() == null
                || cocina.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de la cocina es obligatorio.");
        }

        if (cocina.getArea() == null
                || cocina.getArea().isBlank()) {

            throw new IllegalArgumentException(
                    "El area de cocina es obligatoria.");
        }

        validarEstado(cocina.getEstado());

        cocina.setNombre(cocina.getNombre().trim());
        cocina.setArea(cocina.getArea().trim());
        cocina.setEstado(cocina.getEstado().trim());
    }

    private void validarEstado(String estado) {

        if (estado == null || estado.isBlank()) {

            throw new IllegalArgumentException(
                    "El estado es obligatorio.");
        }
    }

    private void validarId(int id) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "Identificador no valido.");
        }
    }
}
