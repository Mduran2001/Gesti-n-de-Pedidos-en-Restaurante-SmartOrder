/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.ReservaDao;
import Dao.MesaDao;
import Dao.ClienteDao;

import Model.Reserva;
import Model.Mesa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author mario
 */
public class ReservaService {

    private final ReservaDao reservaDao;
    private final MesaDao mesaDao;
    private final ClienteDao clienteDao;

    public ReservaService(
            ReservaDao reservaDao,
            MesaDao mesaDao,
            ClienteDao clienteDao) {

        this.reservaDao = Objects.requireNonNull(reservaDao);
        this.mesaDao = Objects.requireNonNull(mesaDao);
        this.clienteDao = Objects.requireNonNull(clienteDao);
    }

    public boolean registrarReserva(Reserva reserva) {

        validarReserva(reserva);
        validarFecha(reserva);
        validarDisponibilidad(reserva, 0);

        return reservaDao.insertar(reserva);
    }

    public Reserva buscarReserva(int idReserva) {

        validarId(idReserva);

        return reservaDao.buscarPorId(idReserva);
    }

    public List<Reserva> listarReservas() {

        return reservaDao.listar();
    }

    public List<Reserva> listarReservasPorCliente(
            int idCliente) {

        validarId(idCliente);

        return reservaDao.listarPorCliente(idCliente);
    }

    public List<Reserva> listarReservasPorMesa(int idMesa) {

        validarId(idMesa);

        return reservaDao.listarPorMesa(idMesa);
    }

    public boolean actualizarReserva(Reserva reserva) {

        validarReserva(reserva);
        validarId(reserva.getIdReserva());

        if (!esCancelada(reserva)) {

            validarFecha(reserva);

            validarDisponibilidad(
                    reserva, reserva.getIdReserva());
        }

        return reservaDao.actualizar(reserva);
    }

    public boolean cancelarReserva(int idReserva) {

        validarId(idReserva);

        Reserva reserva
                = reservaDao.buscarPorId(idReserva);

        if (reserva == null) {
            return false;
        }

        reserva.setEstadoPedido("Cancelada");

        return reservaDao.actualizar(reserva);
    }

    public boolean eliminarReserva(int idReserva) {

        validarId(idReserva);

        return reservaDao.eliminar(idReserva);
    }

    private void validarReserva(Reserva reserva) {

        if (reserva == null) {

            throw new IllegalArgumentException(
                    "Reserva no valida.");
        }

        if (reserva.getIdMesa() == null
                || reserva.getIdMesa() <= 0) {

            throw new IllegalArgumentException(
                    "Debe seleccionar una mesa.");
        }

        if (reserva.getIdCliente() == null
                || reserva.getIdCliente() <= 0) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un cliente.");
        }

        if (reserva.getNumeroPersonas() <= 0) {

            throw new IllegalArgumentException(
                    "El numero de personas debe ser mayor que cero.");
        }

        if (reserva.getFechaReserva() == null) {

            throw new IllegalArgumentException(
                    "Debe indicar la fecha de la reserva.");
        }

        if (reserva.getTipoPedido() == null
                || reserva.getTipoPedido().isBlank()) {

            throw new IllegalArgumentException(
                    "El tipo de pedido es obligatorio.");
        }

        if (reserva.getEstadoPedido() == null
                || reserva.getEstadoPedido().isBlank()) {

            throw new IllegalArgumentException(
                    "El estado de la reserva es obligatorio.");
        }

        Mesa mesa = mesaDao.buscarPorId(
                reserva.getIdMesa());

        if (mesa == null) {

            throw new IllegalArgumentException(
                    "La mesa seleccionada no existe.");
        }

        if (clienteDao.buscarPorId(
                reserva.getIdCliente()) == null) {

            throw new IllegalArgumentException(
                    "El cliente seleccionado no existe.");
        }

        if (reserva.getNumeroPersonas()
                > mesa.getCapacidad()) {

            throw new IllegalArgumentException(
                    "La cantidad de personas supera "
                    + "la capacidad de la mesa.");
        }

        if (!esCancelada(reserva)
                && "Mantenimiento".equalsIgnoreCase(
                        mesa.getEstado())) {

            throw new IllegalArgumentException(
                    "La mesa se encuentra en mantenimiento.");
        }
    }

    private void validarFecha(Reserva reserva) {

        if (reserva.getFechaReserva().isBefore(
                LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "La fecha de reserva no puede estar en el pasado.");
        }
    }

    private void validarDisponibilidad(
            Reserva reserva, int idExcluido) {

        if (esCancelada(reserva)) {
            return;
        }

        LocalDateTime inicio
                = reserva.getFechaReserva();

        LocalDateTime fin = inicio.plusHours(2);

        for (Reserva existente
                : reservaDao.listarPorMesa(reserva.getIdMesa())) {

            if (existente.getIdReserva() == idExcluido
                    || esCancelada(existente)
                    || existente.getFechaReserva() == null) {

                continue;
            }

            LocalDateTime inicioExistente
                    = existente.getFechaReserva();

            LocalDateTime finExistente
                    = inicioExistente.plusHours(2);

            boolean conflicto
                    = inicio.isBefore(finExistente)
                    && fin.isAfter(inicioExistente);

            if (conflicto) {

                throw new IllegalArgumentException(
                        "La mesa ya tiene una reserva "
                        + "en ese horario.");
            }
        }
    }

    private boolean esCancelada(Reserva reserva) {

        return "Cancelada".equalsIgnoreCase(
                reserva.getEstadoPedido())
                || "Cancelado".equalsIgnoreCase(
                        reserva.getEstadoPedido());
    }

    private void validarId(int id) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "Identificador no valido.");
        }
    }
}
