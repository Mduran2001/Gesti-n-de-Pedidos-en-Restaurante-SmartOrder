/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ClientHandler;

import DaoImp.MesaDaoImp;

import Model.Mesa;

import Servicios.MesaService;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

/**
 *
 * @author mario
 */
public class MesaHandler {

    private final MesaService servicio;
    private final AutenticacionHandler autenticacion;

    public MesaHandler(AutenticacionHandler autenticacion) {

        this.autenticacion = autenticacion;
        this.servicio = new MesaService(new MesaDaoImp());
    }

    public String procesar(String comando, String[] partes) {

        if (!autenticacion.existeSesionActiva()) {
            return "Usuario no encontrado";
        }

        switch (comando) {

            case "REGISTRAR_MESA":

                if (!autenticacion.esAdministrador()) {
                    return "Permisos insuficientes";
                }

                validar(partes, 5);

                return resultado(
                        servicio.registrarMesa(
                                construirMesa(partes, false)
                        )
                );

            case "BUSCAR_MESA":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero", "Cajero")) {

                    return "Permisos insuficientes";
                }

                validar(partes, 2);

                Mesa mesa = servicio.buscarMesa(
                        Integer.parseInt(partes[1])
                );

                return mesa == null
                        ? "Mesa no encontrada"
                        : "OK" + convertir(mesa);

            case "LISTAR_MESAS":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero", "Cajero")) {

                    return "Permisos insuficientes";
                }

                validar(partes, 1);

                return convertirLista(
                        servicio.listarMesas()
                );

            case "LISTAR_MESAS_DISPONIBLES":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero", "Cajero")) {

                    return "Permisos insuficientes";
                }

                validar(partes, 1);

                return convertirLista(
                        servicio.listarMesasDisponibles()
                );

            case "ACTUALIZAR_MESA":

                if (!autenticacion.esAdministrador()) {
                    return "Permisos insuficientes";
                }

                validar(partes, 6);

                return resultado(
                        servicio.actualizarMesa(
                                construirMesa(partes, true)
                        )
                );

            case "ELIMINAR_MESA":

                if (!autenticacion.esAdministrador()) {
                    return "Permisos insuficientes";
                }

                validar(partes, 2);

                return resultado(
                        servicio.eliminarMesa(
                                Integer.parseInt(partes[1])
                        )
                );

            case "CAMBIAR_ESTADO_MESA":

                if (!autenticacion.tieneRol(
                        "Administrador", "Mesero")) {

                    return "Permisos insuficientes";
                }

                validar(partes, 3);

                return resultado(
                        servicio.cambiarEstado(
                                Integer.parseInt(partes[1]),
                                decodificar(partes[2])
                        )
                );

            default:
                return "Comando no reconocido";
        }
    }

    private Mesa construirMesa(
            String[] partes,
            boolean actualizar) {

        Mesa mesa = new Mesa();
        int posicion = 1;

        if (actualizar) {

            mesa.setIdMesa(
                    Integer.parseInt(partes[posicion++])
            );
        }

        mesa.setNumero(
                Integer.parseInt(partes[posicion++])
        );

        mesa.setCapacidad(
                Integer.parseInt(partes[posicion++])
        );

        mesa.setEstado(
                decodificar(partes[posicion++])
        );

        mesa.setDescripcion(
                decodificar(partes[posicion])
        );

        mesa.setIdUsuario(
                autenticacion.obtenerIdUsuario()
        );

        return mesa;
    }

    private String convertir(Mesa mesa) {

        return mesa.getIdMesa() + " "
                + mesa.getNumero() + " "
                + (mesa.getIdUsuario() == null
                ? " " : mesa.getIdUsuario()) + " "
                + mesa.getCapacidad() + " "
                + codificar(mesa.getEstado()) + " "
                + codificar(mesa.getDescripcion());
    }

    private String convertirLista(List<Mesa> mesas) {

        StringBuilder respuesta = new StringBuilder("OK");

        for (Mesa mesa : mesas) {

            if (respuesta.length() > 3) {
                respuesta.append(";");
            }

            respuesta.append(convertir(mesa));
        }

        return respuesta.toString();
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