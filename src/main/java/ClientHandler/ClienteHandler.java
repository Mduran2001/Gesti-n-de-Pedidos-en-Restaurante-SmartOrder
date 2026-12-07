package ClientHandler;

import Sockets.GestorConexiones;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.logging.Logger;


/**
 *
 * @author mario
 */
public class ClienteHandler implements Runnable {

    private static final int MAX_MENSAJE = 1024;
    private static final int TIEMPO_ESPERA = 300000;

    private static final Logger LOGGER
            = Logger.getLogger("SmartOrder.ClienteHandler");

    private static final Logger SEGURIDAD
            = Logger.getLogger("SmartOrder.Seguridad");

    private final Socket socket;
    private final GestorConexiones gestor;

    private final AutenticacionHandler autenticacionHandler;
    private final MesaHandler mesaHandler;
    private final ProductoHandler productoHandler;
    private final PedidoHandler pedidoHandler;
    private final FacturaHandler facturaHandler;

    public ClienteHandler(Socket socket, GestorConexiones gestor) {

        this.socket = socket;
        this.gestor = gestor;

        this.autenticacionHandler = new AutenticacionHandler(socket);
        this.mesaHandler = new MesaHandler(autenticacionHandler);
        this.productoHandler = new ProductoHandler(autenticacionHandler);
        this.pedidoHandler = new PedidoHandler(autenticacionHandler);
        this.facturaHandler = new FacturaHandler(autenticacionHandler);
    }

    @Override
    public void run() {

        try (
                Socket conexion = socket;
                BufferedReader entrada = new BufferedReader(
                        new InputStreamReader(
                                conexion.getInputStream(),
                                StandardCharsets.UTF_8
                        )
                );
                PrintWriter salida = new PrintWriter(
                        conexion.getOutputStream(),
                        true,
                        StandardCharsets.UTF_8
                )
        ) {

            conexion.setSoTimeout(TIEMPO_ESPERA);

            String mensaje;

            while ((mensaje = leerMensaje(entrada)) != null) {

                String respuesta = procesarSolicitud(mensaje);

                salida.println(respuesta);

                if (salida.checkError()
                        || "ADIOS".equals(respuesta)) {
                    break;
                }
            }

        } catch (SocketTimeoutException e) {

            LOGGER.warning(
                    "Conexion cerrada por inactividad."
            );

        } catch (IOException e) {

            LOGGER.warning(
                    "Conexion interrumpida: "
                    + e.getClass().getSimpleName()
            );

        } finally {

            autenticacionHandler.limpiarSesion();
            gestor.retirar(socket);

            LOGGER.info(
                    "Cliente desconectado: "
                    + socket.getRemoteSocketAddress()
            );

            LOGGER.info(
                    "Clientes activos: "
                    + gestor.cantidadConectados()
            );
        }
    }

    private String leerMensaje(BufferedReader entrada)
            throws IOException {

        StringBuilder mensaje = new StringBuilder();

        int caracter;

        while ((caracter = entrada.read()) != -1) {

            if (caracter == '\n') {
                return mensaje.toString();
            }

            if (caracter == '\r') {
                continue;
            }

            if (mensaje.length() >= MAX_MENSAJE) {

                SEGURIDAD.warning(
                        "Solicitud rechazada por superar "
                        + "el limite de caracteres."
                );

                throw new IOException(
                        "Mensaje demasiado largo"
                );
            }

            mensaje.append((char) caracter);
        }

        return null;
    }

    private String procesarSolicitud(String mensaje) {

        if (mensaje == null || mensaje.isBlank()) {

            SEGURIDAD.warning(
                    "Solicitud vacia recibida."
            );

            return "Solicitud vacia";
        }

        String[] partes = mensaje.split("[| ]", -1);

        String comando = partes[0]
                .trim()
                .toUpperCase(Locale.ROOT);

        try {

            return switch (comando) {

                case "PING" ->
                    "PONG";

                case "SALIR" -> {

                    autenticacionHandler.limpiarSesion();

                    yield "ADIOS";
                }

                case "LOGIN", "LOGOUT", "SESION",
                     "REGISTRAR_USUARIO", "REGISTRAR_MIEMBRO",
                     "LISTAR_USUARIOS", "LISTAR_ROLES",
                     "ASIGNAR_ROL" ->

                    autenticacionHandler.procesar(
                            comando, partes
                    );

                case "REGISTRAR_MESA", "BUSCAR_MESA",
                     "LISTAR_MESAS", "LISTAR_MESAS_DISPONIBLES",
                     "ACTUALIZAR_MESA", "ELIMINAR_MESA",
                     "CAMBIAR_ESTADO_MESA" ->

                    mesaHandler.procesar(
                            comando, partes
                    );

                case "REGISTRAR_PRODUCTO", "BUSCAR_PRODUCTO",
                     "LISTAR_PRODUCTOS", "LISTAR_PRODUCTOS_CATEGORIA",
                     "LISTAR_PRODUCTOS_DISPONIBLES",
                     "ACTUALIZAR_PRODUCTO", "ELIMINAR_PRODUCTO",
                     "CAMBIAR_DISPONIBILIDAD_PRODUCTO" ->

                    productoHandler.procesar(
                            comando, partes
                    );

                case "REGISTRAR_PEDIDO", "BUSCAR_PEDIDO",
                     "LISTAR_PEDIDOS", "LISTAR_PEDIDOS_CLIENTE",
                     "LISTAR_PEDIDOS_ESTADO", "ACTUALIZAR_PEDIDO",
                     "CAMBIAR_ESTADO_PEDIDO", "CANCELAR_PEDIDO",
                     "ELIMINAR_PEDIDO", "AGREGAR_DETALLE_PEDIDO",
                     "LISTAR_DETALLES_PEDIDO",
                     "ACTUALIZAR_DETALLE_PEDIDO",
                     "ELIMINAR_DETALLE_PEDIDO",
                     "CALCULAR_SUBTOTAL_PEDIDO" ->

                    pedidoHandler.procesar(
                            comando, partes
                    );

                case "REGISTRAR_FACTURA", "BUSCAR_FACTURA",
                     "BUSCAR_FACTURA_PEDIDO", "LISTAR_FACTURAS",
                     "ELIMINAR_FACTURA", "REGISTRAR_PAGO",
                     "BUSCAR_PAGO", "LISTAR_PAGOS",
                     "LISTAR_PAGOS_PEDIDO",
                     "CALCULAR_TOTAL_PAGADO",
                     "CALCULAR_TOTAL_FACTURA" ->

                    facturaHandler.procesar(
                            comando, partes
                    );

                default -> {

                    SEGURIDAD.warning(
                            "Solicitud con comando no reconocido."
                    );

                    yield "Comando no reconocido";
                }
            };

        } catch (IllegalArgumentException e) {

            SEGURIDAD.warning(
                    "Solicitud rechazada por datos invalidos."
            );

            return "Datos invalidos";

        } catch (RuntimeException e) {

            LOGGER.severe(
                    "Error interno al procesar solicitud: "
                    + e.getClass().getSimpleName()
            );

            return "Error interno del servidor vaya por un cafe y vuelva a intentar nuevamente";
        }
    }
}