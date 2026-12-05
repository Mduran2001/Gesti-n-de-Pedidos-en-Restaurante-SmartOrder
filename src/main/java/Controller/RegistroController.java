package Controller;

import Sockets.ClienteSocket;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;

/**
 * Registro publico de miembros. El cliente NO envia rol: el servidor
 * asigna siempre el rol base (el de menor privilegio).
 *
 * @author mario
 */
public class RegistroController {

    private final ClienteSocket cliente;

    public RegistroController(ClienteSocket cliente) {

        this.cliente = Objects.requireNonNull(cliente);
    }

    public String registrarMiembro(
            String nombre,
            String apellido,
            String correo,
            String contrasena) throws IOException {

        if (nombre == null || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar el nombre.");
        }

        if (apellido == null || apellido.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar el apellido.");
        }

        if (correo == null || correo.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar el correo.");
        }

        if (contrasena == null || contrasena.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar la contrasena.");
        }

        String solicitud = "REGISTRAR_MIEMBRO|"
                + codificar(nombre.trim()) + "|"
                + codificar(apellido.trim()) + "|"
                + codificar(correo.trim()) + "|"
                + codificar(contrasena);

        return cliente.enviar(solicitud);
    }

    private String codificar(String valor) {

        return Base64.getEncoder().encodeToString(
                valor.getBytes(StandardCharsets.UTF_8));
    }
}