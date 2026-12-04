/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.CajaDao;
import Dao.UsuarioDao;
import Model.Caja;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author mario
 */
public class CajaService {

    private final CajaDao cajaDao;
    private final UsuarioDao usuarioDao;

    public CajaService(
            CajaDao cajaDao,
            UsuarioDao usuarioDao) {

        this.cajaDao = Objects.requireNonNull(cajaDao);
        this.usuarioDao = Objects.requireNonNull(usuarioDao);
    }

    public boolean abrirCaja(Caja caja) {

        validarCaja(caja);

        boolean cajaAbierta = cajaDao
                .listarPorUsuario(caja.getIdUsuario())
                .stream()
                .anyMatch(item -> "Abierta".equalsIgnoreCase(
                item.getEstadoCaja()));

        if (cajaAbierta) {

            throw new IllegalArgumentException(
                    "El usuario ya tiene una caja abierta.");
        }

        caja.setFechaInicio(LocalDate.now());
        caja.setFechaFin(null);
        caja.setEstadoCaja("Abierta");

        return cajaDao.insertar(caja);
    }

    public boolean cerrarCaja(int idCaja) {

        validarId(idCaja);

        Caja caja = cajaDao.buscarPorId(idCaja);

        if (caja == null) {
            return false;
        }

        if (!"Abierta".equalsIgnoreCase(
                caja.getEstadoCaja())) {

            throw new IllegalArgumentException(
                    "La caja no se encuentra abierta.");
        }

        caja.setFechaFin(LocalDate.now());
        caja.setEstadoCaja("Cerrada");

        validarFechas(caja);

        return cajaDao.actualizar(caja);
    }

    public Caja buscarCaja(int idCaja) {

        validarId(idCaja);

        return cajaDao.buscarPorId(idCaja);
    }

    public List<Caja> listarCajas() {

        return cajaDao.listar();
    }

    public List<Caja> listarCajasPorUsuario(
            int idUsuario) {

        validarId(idUsuario);

        return cajaDao.listarPorUsuario(idUsuario);
    }

    public List<Caja> listarCajasAbiertas() {

        return cajaDao.listarPorEstado("Abierta");
    }

    public List<Caja> listarCajasCerradas() {

        return cajaDao.listarPorEstado("Cerrada");
    }

    public boolean actualizarCaja(Caja caja) {

        validarCaja(caja);
        validarId(caja.getIdCaja());
        validarFechas(caja);

        if ("Abierta".equalsIgnoreCase(
                caja.getEstadoCaja())) {

            if (caja.getFechaFin() != null) {

                throw new IllegalArgumentException(
                        "Una caja abierta no debe tener "
                        + "fecha de cierre.");
            }

            boolean duplicada = cajaDao
                    .listarPorUsuario(caja.getIdUsuario())
                    .stream()
                    .anyMatch(item
                            -> item.getIdCaja() != caja.getIdCaja()
                    && "Abierta".equalsIgnoreCase(
                            item.getEstadoCaja()));

            if (duplicada) {

                throw new IllegalArgumentException(
                        "El usuario ya tiene otra caja abierta.");
            }

        } else if ("Cerrada".equalsIgnoreCase(
                caja.getEstadoCaja())) {

            if (caja.getFechaFin() == null) {

                throw new IllegalArgumentException(
                        "Debe indicar la fecha de cierre.");
            }

        } else {

            throw new IllegalArgumentException(
                    "Estado de caja no valido.");
        }

        return cajaDao.actualizar(caja);
    }

    public boolean eliminarCaja(int idCaja) {

        validarId(idCaja);

        Caja caja = cajaDao.buscarPorId(idCaja);

        if (caja == null) {
            return false;
        }

        if ("Abierta".equalsIgnoreCase(
                caja.getEstadoCaja())) {

            throw new IllegalArgumentException(
                    "No se puede eliminar una caja abierta.");
        }

        return cajaDao.eliminar(idCaja);
    }

    private void validarCaja(Caja caja) {

        if (caja == null) {

            throw new IllegalArgumentException(
                    "Caja no valida.");
        }

        if (caja.getIdUsuario() == null
                || caja.getIdUsuario() <= 0) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un usuario.");
        }

        if (usuarioDao.buscarPorId(
                caja.getIdUsuario()) == null) {

            throw new IllegalArgumentException(
                    "El usuario no existe.");
        }

        if (caja.getIdSesion() != null
                && caja.getIdSesion() <= 0) {

            throw new IllegalArgumentException(
                    "ID de sesion no valido.");
        }
    }

    private void validarFechas(Caja caja) {

        if (caja.getFechaInicio() == null) {

            throw new IllegalArgumentException(
                    "La fecha de apertura es obligatoria.");
        }

        if (caja.getFechaInicio().isAfter(
                LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La fecha de apertura no puede ser futura.");
        }

        if (caja.getFechaFin() != null) {

            if (caja.getFechaFin().isBefore(
                    caja.getFechaInicio())) {

                throw new IllegalArgumentException(
                        "La fecha de cierre no puede ser "
                        + "anterior a la apertura.");
            }

            if (caja.getFechaFin().isAfter(
                    LocalDate.now())) {

                throw new IllegalArgumentException(
                        "La fecha de cierre no puede ser futura.");
            }
        }
    }

    private void validarId(int id) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "Identificador no valido.");
        }
    }
}
