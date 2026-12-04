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
public class ProductoController {

    private final ClienteSocket cliente;

    public ProductoController(ClienteSocket cliente) {

        this.cliente = Objects.requireNonNull(cliente);
    }

    public String registrarProducto(
            int idCategoria,
            String nombre,
            String descripcion,
            double precio,
            boolean disponibilidad) throws IOException {

        validarProducto(idCategoria, nombre, precio);

        String solicitud = "REGISTRAR_PRODUCTO "
                + idCategoria + " "
                + codificar(nombre.trim()) + " "
                + codificar(descripcion) + " "
                + precio + " "
                + disponibilidad;

        return cliente.enviar(solicitud);
    }

    public String buscarProducto(int idProducto)
            throws IOException {

        validarId(idProducto);

        return cliente.enviar(
                "BUSCAR_PRODUCTO " + idProducto);
    }

    public String listarProductos()
            throws IOException {

        return cliente.enviar("LISTAR_PRODUCTOS");
    }

    public String listarProductosPorCategoria(
            int idCategoria) throws IOException {

        if (idCategoria <= 0) {

            throw new IllegalArgumentException(
                    "Categoria no valida.");
        }

        return cliente.enviar(
                "LISTAR_PRODUCTOS_CATEGORIA "
                + idCategoria);
    }

    public String listarProductosDisponibles()
            throws IOException {

        return cliente.enviar(
                "LISTAR_PRODUCTOS_DISPONIBLES");
    }

    public String actualizarProducto(
            int idProducto,
            int idCategoria,
            String nombre,
            String descripcion,
            double precio,
            boolean disponibilidad) throws IOException {

        validarId(idProducto);

        validarProducto(idCategoria, nombre, precio);

        String solicitud = "ACTUALIZAR_PRODUCTO "
                + idProducto + " "
                + idCategoria + " "
                + codificar(nombre.trim()) + " "
                + codificar(descripcion) + " "
                + precio + " "
                + disponibilidad;

        return cliente.enviar(solicitud);
    }

    public String eliminarProducto(int idProducto)
            throws IOException {

        validarId(idProducto);

        return cliente.enviar(
                "ELIMINAR_PRODUCTO " + idProducto);
    }

    public String cambiarDisponibilidad(
            int idProducto,
            boolean disponibilidad) throws IOException {

        validarId(idProducto);

        String solicitud = "CAMBIAR_DISPONIBILIDAD_PRODUCTO "
                + idProducto + " "
                + disponibilidad;

        return cliente.enviar(solicitud);
    }

    private void validarId(int idProducto) {

        if (idProducto <= 0) {

            throw new IllegalArgumentException(
                    "ID de producto no valido.");
        }
    }

    private void validarProducto(
            int idCategoria,
            String nombre,
            double precio) {

        if (idCategoria <= 0) {

            throw new IllegalArgumentException(
                    "Debe seleccionar una categoria.");
        }

        if (nombre == null || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar el nombre del producto.");
        }

        if (!Double.isFinite(precio) || precio < 0) {

            throw new IllegalArgumentException(
                    "El precio no es valido.");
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
