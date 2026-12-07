/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ClientHandler;

import DaoImp.ProductoDaoImp;

import Model.Producto;

import Servicios.ProductoService;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

/**
 *
 * @author mario
 */
public class ProductoHandler {

    private final ProductoService servicio;
    private final AutenticacionHandler autenticacion;

    public ProductoHandler(
            AutenticacionHandler autenticacion) {

        this.autenticacion = autenticacion;

        this.servicio = new ProductoService(
                new ProductoDaoImp()
        );
    }

    public String procesar(String comando, String[] partes) {

        if (!autenticacion.existeSesionActiva()) {
            return "Usuario no autenticado";
        }

        switch (comando) {

            case "REGISTRAR_PRODUCTO":

                if (!autenticacion.esAdministrador()) {
                    return "Permisos insuficientes";
                }

                validar(partes, 6);

                return resultado(
                        servicio.registrarProducto(
                                construirProducto(partes, false)
                        )
                );

            case "BUSCAR_PRODUCTO":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero",
                        "Cocinero", "Cajero")) {

                    return "Permisos insuficientes";
                }

                validar(partes, 2);

                Producto producto = servicio.buscarProducto(
                        Integer.parseInt(partes[1])
                );

                return producto == null
                        ? "Producto no encontrado"
                        : "OK" + convertir(producto);

            case "LISTAR_PRODUCTOS":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero",
                        "Cocinero", "Cajero")) {

                    return "Permisos insuficientes";
                }

                validar(partes, 1);

                return convertirLista(
                        servicio.listarProductos()
                );

            case "LISTAR_PRODUCTOS_CATEGORIA":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero",
                        "Cocinero", "Cajero")) {

                    return "Permisos insuficientes";
                }

                validar(partes, 2);

                return convertirLista(
                        servicio.listarProductosPorCategoria(
                                Integer.parseInt(partes[1])
                        )
                );

            case "LISTAR_PRODUCTOS_DISPONIBLES":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero",
                        "Cocinero", "Cajero", "Cliente")) {

                    return "Permisos insuficientes";
                }

                validar(partes, 1);

                return convertirLista(
                        servicio.listarProductosDisponibles()
                );

            case "ACTUALIZAR_PRODUCTO":

                if (!autenticacion.esAdministrador()) {
                    return "Permisos insuficientes";
                }

                validar(partes, 7);

                return resultado(
                        servicio.actualizarProducto(
                                construirProducto(partes, true)
                        )
                );

            case "ELIMINAR_PRODUCTO":

                if (!autenticacion.esAdministrador()) {
                    return "Permisos insuficientes";
                }

                validar(partes, 2);

                return resultado(
                        servicio.eliminarProducto(
                                Integer.parseInt(partes[1])
                        )
                );

            case "CAMBIAR_DISPONIBILIDAD_PRODUCTO":

                if (!autenticacion.esAdministrador()) {
                    return "Permisos insuficientes";
                }

                validar(partes, 3);

                return resultado(
                        servicio.cambiarDisponibilidad(
                                Integer.parseInt(partes[1]),
                                convertirBoolean(partes[2])
                        )
                );

            default:
                return "Comando no reconocido";
        }
    }

    private Producto construirProducto(
            String[] partes,
            boolean actualizar) {

        Producto producto = new Producto();
        int posicion = 1;

        if (actualizar) {

            producto.setIdProducto(
                    Integer.parseInt(partes[posicion++])
            );
        }

        producto.setIdCategoria(
                Integer.parseInt(partes[posicion++])
        );

        producto.setNombre(
                decodificar(partes[posicion++])
        );

        producto.setDescripcion(
                decodificar(partes[posicion++])
        );

        producto.setPrecio(
                Double.parseDouble(partes[posicion++])
        );

        producto.setDisponibilidad(
                convertirBoolean(partes[posicion])
        );

        return producto;
    }

    private String convertir(Producto producto) {

        return producto.getIdProducto() + " "
                + producto.getIdCategoria() + " "
                + codificar(producto.getNombre()) + " "
                + codificar(producto.getDescripcion()) + " "
                + producto.getPrecio() + " "
                + producto.getDisponibilidad();
    }

    private String convertirLista(List<Producto> productos) {

        StringBuilder respuesta = new StringBuilder("OK");

        for (Producto producto : productos) {

            if (respuesta.length() > 3) {
                respuesta.append(";");
            }

            respuesta.append(convertir(producto));
        }

        return respuesta.toString();
    }

    private boolean convertirBoolean(String valor) {

        if (!"true".equalsIgnoreCase(valor)
                && !"false".equalsIgnoreCase(valor)) {

            throw new IllegalArgumentException(
                    "Disponibilidad incorrecta"
            );
        }

        return Boolean.parseBoolean(valor);
    }

    private String resultado(boolean exito) {

        return exito
                ? "Operacion realizada correctamente"
                : "No se pudo realizar la operacion";
    }

    private void validar(String[] partes, int cantidad) {

        if (partes.length != cantidad) {
            throw new IllegalArgumentException(
                    "Solicitud incorrecta"
            );
        }
    }

    private String codificar(String valor) {

        return Base64.getEncoder().encodeToString(
                (valor == null ? "" : valor)
                        .getBytes(StandardCharsets.UTF_8)
        );
    }

    private String decodificar(String valor) {

        return new String(
                Base64.getDecoder().decode(valor),
                StandardCharsets.UTF_8
        );
    }
}