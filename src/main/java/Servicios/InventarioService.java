/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.InventarioDao;
import Model.Inventario;

import java.util.List;
import java.util.Objects;

/**
 *
 * @author mario
 */
public class InventarioService {

    private final InventarioDao inventarioDao;

    public InventarioService(
            InventarioDao inventarioDao) {

        this.inventarioDao
                = Objects.requireNonNull(inventarioDao);
    }

    public boolean registrarInventario(
            Inventario inventario) {

        validarInventario(inventario);
        actualizarDisponibilidad(inventario);

        return inventarioDao.insertar(inventario);
    }

    public Inventario buscarInventario(
            int idInventario) {

        validarId(idInventario);

        return inventarioDao.buscarPorId(idInventario);
    }

    public List<Inventario> listarInventarios() {

        return inventarioDao.listar();
    }

    public List<Inventario> listarPorDisponibilidad(
            String disponibilidad) {

        if (disponibilidad == null
                || disponibilidad.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe indicar la disponibilidad.");
        }

        return inventarioDao.listarPorDisponibilidad(
                disponibilidad.trim());
    }

    public boolean actualizarInventario(
            Inventario inventario) {

        validarInventario(inventario);
        validarId(inventario.getIdInventario());

        actualizarDisponibilidad(inventario);

        return inventarioDao.actualizar(inventario);
    }

    public boolean aumentarCantidad(
            int idInventario, int cantidad) {

        validarId(idInventario);
        validarCantidadMovimiento(cantidad);

        Inventario inventario
                = inventarioDao.buscarPorId(idInventario);

        if (inventario == null) {
            return false;
        }

        validarInventario(inventario);

        int nuevaCantidad = Math.addExact(
                inventario.getCantidad(), cantidad);

        inventario.setCantidad(nuevaCantidad);

        actualizarDisponibilidad(inventario);

        return inventarioDao.actualizar(inventario);
    }

    public boolean disminuirCantidad(
            int idInventario, int cantidad) {

        validarId(idInventario);
        validarCantidadMovimiento(cantidad);

        Inventario inventario
                = inventarioDao.buscarPorId(idInventario);

        if (inventario == null) {
            return false;
        }

        validarInventario(inventario);

        if (inventario.getCantidad() < cantidad) {

            throw new IllegalArgumentException(
                    "No hay suficientes existencias.");
        }

        inventario.setCantidad(
                inventario.getCantidad() - cantidad);

        inventario.setInventarioLleno(false);

        actualizarDisponibilidad(inventario);

        return inventarioDao.actualizar(inventario);
    }

    public boolean eliminarInventario(
            int idInventario) {

        validarId(idInventario);

        return inventarioDao.eliminar(idInventario);
    }

    public List<Inventario> listarInventariosAgotados() {

        return inventarioDao.listar()
                .stream()
                .filter(item
                        -> item.getCantidad() != null
                && item.getCantidad() == 0)
                .toList();
    }

    private void actualizarDisponibilidad(
            Inventario inventario) {

        if (inventario.getCantidad() == 0) {

            inventario.setDisponibilidad("Agotado");
            inventario.setInventarioLleno(false);

        } else {

            inventario.setDisponibilidad("Disponible");
        }
    }

    private void validarInventario(
            Inventario inventario) {

        if (inventario == null) {

            throw new IllegalArgumentException(
                    "Inventario no valido.");
        }

        if (inventario.getCantidad() == null
                || inventario.getCantidad() < 0) {

            throw new IllegalArgumentException(
                    "La cantidad no puede ser negativa.");
        }

        if (inventario.getInventarioLleno() == null) {

            inventario.setInventarioLleno(false);
        }
    }

    private void validarCantidadMovimiento(
            int cantidad) {

        if (cantidad <= 0) {

            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero.");
        }
    }

    private void validarId(int id) {

        if (id <= 0) {

            throw new IllegalArgumentException(
                    "Identificador no valido.");
        }
    }
}
