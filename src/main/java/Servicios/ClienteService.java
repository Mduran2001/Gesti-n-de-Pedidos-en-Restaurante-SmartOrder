/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Dao.ClienteDao;
import Model.Cliente;

import java.util.List;
import java.util.Objects;

/**
 *
 * @author mario
 */
public class ClienteService {

    private final ClienteDao clienteDao;

    public ClienteService(ClienteDao clienteDao) {
        this.clienteDao = Objects.requireNonNull(clienteDao);
    }

    public boolean registrarCliente(Cliente cliente) {

        validarCliente(cliente);

        return clienteDao.insertar(cliente);
    }

    public Cliente buscarCliente(int idCliente) {

        validarId(idCliente);

        return clienteDao.buscarPorId(idCliente);
    }

    public Cliente buscarPorCorreo(String correo) {

        if (correo == null || correo.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar un correo.");
        }

        return clienteDao.buscarPorCorreo(correo.trim());
    }

    public List<Cliente> listarClientes() {

        return clienteDao.listar();
    }

    public boolean actualizarCliente(Cliente cliente) {

        validarCliente(cliente);
        validarId(cliente.getIdCliente());

        return clienteDao.actualizar(cliente);
    }

    public boolean eliminarCliente(int idCliente) {

        validarId(idCliente);

        return clienteDao.eliminar(idCliente);
    }

    private void validarCliente(Cliente cliente) {

        if (cliente == null) {

            throw new IllegalArgumentException(
                    "Cliente no valido.");
        }

        if (cliente.getNombreCliente() == null
                || cliente.getNombreCliente().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre del cliente es obligatorio.");
        }

        if (cliente.getCorreoCliente() != null
                && !cliente.getCorreoCliente().isBlank()
                && !cliente.getCorreoCliente().trim().matches(
                        " ")) {

            throw new IllegalArgumentException(
                    "El correo del cliente no es valido.");
        }

        cliente.setNombreCliente(
                cliente.getNombreCliente().trim());

        if (cliente.getCorreoCliente() != null) {

            cliente.setCorreoCliente(
                    cliente.getCorreoCliente().trim());
        }

        if (cliente.getTelefonoCliente() != null) {

            cliente.setTelefonoCliente(
                    cliente.getTelefonoCliente().trim());
        }

        if (cliente.getDescripcionCliente() != null) {

            cliente.setDescripcionCliente(
                    cliente.getDescripcionCliente().trim());
        }
    }

    private void validarId(int idCliente) {

        if (idCliente <= 0) {

            throw new IllegalArgumentException(
                    "ID de cliente no valido.");
        }
    }
}
