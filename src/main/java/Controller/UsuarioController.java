package Controller;

import Sockets.ClienteSocket;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

/**
 * @author Nacho
 */
public class UsuarioController {

    public record UsuarioItem(
            int idUsuario,
            int idRol,
            String nombre,
            String apellido,
            String correo) {

    }

    public record RolItem(int idRol, String nombre) {

    }

    private final ClienteSocket cliente;

    public UsuarioController(ClienteSocket cliente) {

        this.cliente = Objects.requireNonNull(cliente);
    }

    public List<UsuarioItem> listarUsuarios() throws IOException {

        List<UsuarioItem> resultado = new ArrayList<>();

        for (String[] c : leerLista(cliente.enviar("LISTAR_USUARIOS"), 5)) {

            resultado.add(new UsuarioItem(
                    Integer.parseInt(c[0]),
                    Integer.parseInt(c[1]),
                    decodificar(c[2]),
                    decodificar(c[3]),
                    decodificar(c[4])));
        }

        return resultado;
    }

    public List<RolItem> listarRoles() throws IOException {

        List<RolItem> resultado = new ArrayList<>();

        for (String[] c : leerLista(cliente.enviar("LISTAR_ROLES"), 2)) {

            resultado.add(new RolItem(
                    Integer.parseInt(c[0]),
                    decodificar(c[1])));
        }

        return resultado;
    }

    public String asignarRol(int idUsuario, int idRol)
            throws IOException {

        if (idUsuario <= 0) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un usuario.");
        }

        if (idRol <= 0) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un rol.");
        }

        return cliente.enviar(
                "ASIGNAR_ROL|" + idUsuario + "|" + idRol);
    }

    private List<String[]> leerLista(String respuesta, int columnas)
            throws IOException {

        if (respuesta == null || !respuesta.startsWith("OK")) {

            throw new IOException(respuesta);
        }

        List<String[]> filas = new ArrayList<>();

        String cuerpo = respuesta.substring(2);

        if (cuerpo.isBlank()) {

            return filas;
        }

        for (String fila : cuerpo.split(";")) {

            String[] campos = fila.split(" ", -1);

            if (campos.length != columnas) {

                throw new IOException("Respuesta invalida del servidor.");
            }

            filas.add(campos);
        }

        return filas;
    }

    private String decodificar(String valor) {

        return new String(
                Base64.getDecoder().decode(valor),
                StandardCharsets.UTF_8);
    }
}