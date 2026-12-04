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
public class MesaController {

    private final ClienteSocket cliente;

    public MesaController(ClienteSocket cliente) {

        this.cliente = Objects.requireNonNull(cliente);
    }

    public String registrarMesa(
            int numero,
            int capacidad,
            String estado,
            String descripcion) throws IOException {

        validarMesa(numero, capacidad, estado);

        String solicitud = "REGISTRAR_MESA "
                + numero + " "
                + capacidad + " "
                + codificar(estado.trim()) + " "
                + codificar(descripcion);

        return cliente.enviar(solicitud);
    }

    public String buscarMesa(int idMesa)
            throws IOException {

        validarId(idMesa);

        return cliente.enviar(
                "BUSCAR_MESA " + idMesa);
    }

    public String listarMesas() throws IOException {

        return cliente.enviar("LISTAR_MESAS");
    }

    public String listarMesasDisponibles()
            throws IOException {

        return cliente.enviar(
                "LISTAR_MESAS_DISPONIBLES");
    }

    public String actualizarMesa(
            int idMesa,
            int numero,
            int capacidad,
            String estado,
            String descripcion) throws IOException {

        validarId(idMesa);

        validarMesa(numero, capacidad, estado);

        String solicitud = "ACTUALIZAR_MESA|"
                + idMesa + " "
                + numero + " "
                + capacidad + " "
                + codificar(estado.trim()) + " "
                + codificar(descripcion);

        return cliente.enviar(solicitud);
    }

    public String eliminarMesa(int idMesa)
            throws IOException {

        validarId(idMesa);

        return cliente.enviar(
                "ELIMINAR_MESA " + idMesa);
    }

    public String cambiarEstado(
            int idMesa,
            String estado) throws IOException {

        validarId(idMesa);

        if (estado == null || estado.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un estado.");
        }

        String solicitud = "CAMBIAR_ESTADO_MESA "
                + idMesa + " "
                + codificar(estado.trim());

        return cliente.enviar(solicitud);
    }

    private void validarId(int idMesa) {

        if (idMesa <= 0) {

            throw new IllegalArgumentException(
                    "ID de mesa no valido.");
        }
    }

    private void validarMesa(
            int numero,
            int capacidad,
            String estado) {

        if (numero <= 0) {

            throw new IllegalArgumentException(
                    "Numero de mesa no valido.");
        }

        if (capacidad <= 0) {

            throw new IllegalArgumentException(
                    "La capacidad debe ser mayor a cero.");
        }

        if (estado == null || estado.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un estado.");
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
