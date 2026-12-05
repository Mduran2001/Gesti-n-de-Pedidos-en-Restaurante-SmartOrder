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
public class MesaConsultaController {

    public record MesaItem(
            int idMesa,
            int numero,
            int capacidad,
            String estado) {

    }

    private final MesaController mesas;

    public MesaConsultaController(ClienteSocket cliente) {

        this.mesas = new MesaController(
                Objects.requireNonNull(cliente));
    }

    public List<MesaItem> listar() throws IOException {

        String respuesta = mesas.listarMesas();

        if (respuesta == null || !respuesta.startsWith("OK")) {

            throw new IOException(respuesta);
        }

        List<MesaItem> lista = new ArrayList<>();

        String cuerpo = respuesta.substring(2);

        if (cuerpo.isBlank()) {

            return lista;
        }

        for (String fila : cuerpo.split(";")) {

            String[] t = fila.split(" ", -1);

            
            int desfase;

            if (t.length == 6) {
                desfase = 0;
            } else if (t.length == 7) {
                desfase = 1;
            } else {
                throw new IOException(
                        "Respuesta invalida del servidor.");
            }

            lista.add(new MesaItem(
                    Integer.parseInt(t[0]),
                    Integer.parseInt(t[1]),
                    Integer.parseInt(t[3 + desfase]),
                    decodificar(t[4 + desfase])));
        }

        return lista;
    }

    private String decodificar(String valor) {

        return new String(
                Base64.getDecoder().decode(valor),
                StandardCharsets.UTF_8);
    }
}