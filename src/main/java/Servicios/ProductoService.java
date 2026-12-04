/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.ProductoDao;
import Model.Producto;

import java.util.List;
import java.util.Objects;

/**
 *
 * @author casti
 */
public class ProductoService {

    private final ProductoDao productoDao;

    public ProductoService(ProductoDao productoDao) {
        this.productoDao = Objects.requireNonNull(productoDao);
    }

    public boolean registrarProducto(Producto producto) {

        validarProducto(producto);

        return productoDao.insertar(producto);
    }

    public Producto buscarProducto(int idProducto) {

        validarId(idProducto);

        return productoDao.buscarPorId(idProducto);
    }

    public List<Producto> listarProductos() {

        return productoDao.listar();
    }

    public List<Producto> listarProductosPorCategoria(
            int idCategoria) {

        if (idCategoria <= 0) {

            throw new IllegalArgumentException(
                    "ID de categoria no valido.");
        }

        return productoDao.listarPorCategoria(idCategoria);
    }

    public List<Producto> listarProductosDisponibles() {

        return productoDao.listar()
                .stream()
                .filter(producto -> Boolean.TRUE.equals(
                producto.getDisponibilidad()))
                .toList();
    }

    public boolean actualizarProducto(Producto producto) {

        validarProducto(producto);
        validarId(producto.getIdProducto());

        return productoDao.actualizar(producto);
    }

    public boolean eliminarProducto(int idProducto) {

        validarId(idProducto);

        return productoDao.eliminar(idProducto);
    }

    public boolean cambiarDisponibilidad(
            int idProducto, boolean disponibilidad) {

        validarId(idProducto);

        Producto producto
                = productoDao.buscarPorId(idProducto);

        if (producto == null) {
            return false;
        }

        producto.setDisponibilidad(disponibilidad);

        return productoDao.actualizar(producto);
    }

    private void validarProducto(Producto producto) {

        if (producto == null) {

            throw new IllegalArgumentException(
                    "Producto no valido.");
        }

        if (producto.getNombre() == null
                || producto.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre del producto es obligatorio.");
        }

        if (producto.getIdCategoria() <= 0) {

            throw new IllegalArgumentException(
                    "Debe seleccionar una categoria.");
        }

        if (!Double.isFinite(producto.getPrecio())
                || producto.getPrecio() < 0) {

            throw new IllegalArgumentException(
                    "El precio del producto no es valido.");
        }

        if (producto.getDisponibilidad() == null) {

            throw new IllegalArgumentException(
                    "Debe indicar la disponibilidad.");
        }

        producto.setNombre(
                producto.getNombre().trim());

        if (producto.getDescripcion() != null) {

            producto.setDescripcion(
                    producto.getDescripcion().trim());
        }
    }

    private void validarId(int idProducto) {

        if (idProducto <= 0) {

            throw new IllegalArgumentException(
                    "ID de producto no valido.");
        }
    }
}
