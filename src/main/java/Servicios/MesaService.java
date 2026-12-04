/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.MesaDao;
import Model.Mesa;

import java.util.List;
import java.util.Objects;

/**
 *
 * @author castti
 */
public class MesaService {

    private final MesaDao mesaDao;

    public MesaService(MesaDao mesaDao) {
        this.mesaDao = Objects.requireNonNull(mesaDao);
    }

    public boolean registrarMesa(Mesa mesa) {

        validarMesa(mesa);
        validarNumeroDuplicado(mesa, 0);

        return mesaDao.insertar(mesa);
    }

    public Mesa buscarMesa(int idMesa) {

        validarId(idMesa);

        return mesaDao.buscarPorId(idMesa);
    }

    public List<Mesa> listarMesas() {

        return mesaDao.listar();
    }

    public List<Mesa> listarMesasDisponibles() {

        return mesaDao.listar()
                .stream()
                .filter(mesa -> "Disponible".equalsIgnoreCase(
                mesa.getEstado()))
                .toList();
    }

    public boolean actualizarMesa(Mesa mesa) {

        validarMesa(mesa);
        validarId(mesa.getIdMesa());

        validarNumeroDuplicado(mesa, mesa.getIdMesa());

        return mesaDao.actualizar(mesa);
    }

    public boolean eliminarMesa(int idMesa) {

        validarId(idMesa);

        return mesaDao.eliminar(idMesa);
    }

    public boolean cambiarEstado(int idMesa, String estado) {

        validarId(idMesa);
        validarEstado(estado);

        Mesa mesa = mesaDao.buscarPorId(idMesa);

        if (mesa == null) {
            return false;
        }

        mesa.setEstado(estado.trim());

        return mesaDao.actualizar(mesa);
    }

    private void validarMesa(Mesa mesa) {

        if (mesa == null) {

            throw new IllegalArgumentException(
                    "Mesa no valida.");
        }

        if (mesa.getNumero() <= 0) {

            throw new IllegalArgumentException(
                    "El numero de mesa debe ser mayor que cero.");
        }

        if (mesa.getCapacidad() <= 0) {

            throw new IllegalArgumentException(
                    "La capacidad debe ser mayor que cero.");
        }

        if (mesa.getIdUsuario() != null
                && mesa.getIdUsuario() <= 0) {

            throw new IllegalArgumentException(
                    "ID de usuario no valido.");
        }

        validarEstado(mesa.getEstado());

        mesa.setEstado(mesa.getEstado().trim());
    }

    private void validarNumeroDuplicado(
            Mesa mesa, int idExcluido) {

        boolean duplicado = mesaDao.listar()
                .stream()
                .anyMatch(item
                        -> item.getNumero() == mesa.getNumero()
                && item.getIdMesa() != idExcluido);

        if (duplicado) {

            throw new IllegalArgumentException(
                    "El numero de mesa ya existe.");
        }
    }

    private void validarEstado(String estado) {

        if (estado == null || estado.isBlank()) {

            throw new IllegalArgumentException(
                    "El estado de la mesa es obligatorio.");
        }
    }

    private void validarId(int idMesa) {

        if (idMesa <= 0) {

            throw new IllegalArgumentException(
                    "ID de mesa no valido.");
        }
    }
}
 