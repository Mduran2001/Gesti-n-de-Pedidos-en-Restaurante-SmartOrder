package View;

import Controller.SesionController;
import View.PedidoView.PedidoRegistro;

import javax.swing.*;
import java.awt.*;
/**
 *
 * @author nacho
 */
public class CocinaView extends JPanel {

    private static final String RECIBIDO = "Recibido";
    private static final String EN_PREPARACION = "En preparación";
    private static final String LISTO = "Listo";
    private static final String ENTREGADO = "Entregado";

    private final JPanel grid;

    public CocinaView() {
        setBackground(new Color(244, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        setLayout(new BorderLayout(0, 18));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Cocina — Comandas en Tiempo Real");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(new Color(23, 28, 38));
        boolean gestiona = SesionController.obtener().puedeGestionarCocina();
        JLabel sub = new JLabel(gestiona
                ? "Revisa el N° de pedido, mesa y detalle, y actualiza el estado: En preparación, Listo o Cerrar pedido."
                : "Aquí puedes ver en qué estado va tu pedido.");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sub.setForeground(new Color(100, 110, 128));
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        grid = new JPanel(new GridLayout(0, 3, 14, 14));
        grid.setOpaque(false);

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(new Color(244, 246, 250));
        add(scroll, BorderLayout.CENTER);

        PedidoView.addPedidoListener(this::refrescar);
        refrescar();
    }

    public void refrescar() {
        grid.removeAll();
        boolean gestiona = SesionController.obtener().puedeGestionarCocina();
        // primero los pedidos activos y al final los ya entregados
        java.util.List<PedidoRegistro> ordenados = new java.util.ArrayList<>();
        for (PedidoRegistro p : PedidoView.getPedidos()) {
            if (!ENTREGADO.equalsIgnoreCase(p.estado)) ordenados.add(p);
        }
        for (PedidoRegistro p : PedidoView.getPedidos()) {
            if (ENTREGADO.equalsIgnoreCase(p.estado)) ordenados.add(p);
        }
        for (PedidoRegistro p : ordenados) {
            JPanel card = new JPanel(new BorderLayout(0, 10));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(210, 216, 226), 1, false),
                    BorderFactory.createEmptyBorder(16, 16, 16, 16)
            ));

            JPanel topRow = new JPanel(new BorderLayout());
            topRow.setOpaque(false);

            JLabel lblEstado = new JLabel(p.estado.toUpperCase());
            lblEstado.setFont(new Font("SansSerif", Font.BOLD, 13));
            if (ENTREGADO.equalsIgnoreCase(p.estado)) {
                lblEstado.setForeground(new Color(107, 114, 128));
            } else if (LISTO.equalsIgnoreCase(p.estado)) {
                lblEstado.setForeground(new Color(22, 163, 74));
            } else if ("En preparación".equalsIgnoreCase(p.estado)) {
                lblEstado.setForeground(new Color(217, 119, 6));
            } else {
                lblEstado.setForeground(new Color(37, 99, 235));
            }

            JLabel lblMesa = new JLabel(p.mesa > 0 ? "Mesa #" + p.mesa : p.tipo);
            lblMesa.setFont(new Font("SansSerif", Font.BOLD, 13));
            lblMesa.setForeground(new Color(23, 28, 38));

            topRow.add(lblEstado, BorderLayout.WEST);
            topRow.add(lblMesa, BorderLayout.EAST);
            card.add(topRow, BorderLayout.NORTH);

            JPanel body = new JPanel();
            body.setOpaque(false);
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

            JLabel lblCod = new JLabel("Pedido: " + p.codigo);
            lblCod.setFont(new Font("SansSerif", Font.BOLD, 16));
            lblCod.setForeground(new Color(23, 28, 38));

            JLabel lblCli = new JLabel("Cliente: " + p.cliente);
            lblCli.setFont(new Font("SansSerif", Font.PLAIN, 13));
            lblCli.setForeground(new Color(100, 110, 128));

            JLabel lblDet = new JLabel("<html><b>Detalle:</b> " + p.detalle + "</html>");
            lblDet.setFont(new Font("SansSerif", Font.PLAIN, 13));
            lblDet.setForeground(new Color(23, 28, 38));

            body.add(lblCod);
            body.add(Box.createVerticalStrut(4));
            body.add(lblCli);
            body.add(Box.createVerticalStrut(8));
            body.add(lblDet);
            card.add(body, BorderLayout.CENTER);

            // Solo Cocinero y Administrador pueden cambiar el estado.
            // El resto (por ejemplo Cliente) solo ve en que estado va.
            if (gestiona) {
                JPanel btnRow = new JPanel(new GridLayout(1, 3, 6, 0));
                btnRow.setOpaque(false);

                String estado = p.estado == null ? RECIBIDO : p.estado;

                JButton btnPrep = crearBoton("En preparación",
                        new Color(254, 243, 199), new Color(146, 64, 14), new Color(217, 119, 6));
                btnPrep.setEnabled(RECIBIDO.equalsIgnoreCase(estado));
                btnPrep.addActionListener(e -> PedidoView.actualizarEstadoPedido(p.codigo, EN_PREPARACION));

                JButton btnListo = crearBoton("Marcar Listo",
                        new Color(220, 252, 231), new Color(20, 83, 45), new Color(22, 163, 74));
                btnListo.setEnabled(RECIBIDO.equalsIgnoreCase(estado) || EN_PREPARACION.equalsIgnoreCase(estado));
                btnListo.addActionListener(e -> PedidoView.actualizarEstadoPedido(p.codigo, LISTO));

                JButton btnCerrar = crearBoton("Cerrar pedido",
                        new Color(229, 231, 235), new Color(31, 41, 55), new Color(107, 114, 128));
                btnCerrar.setEnabled(LISTO.equalsIgnoreCase(estado));
                btnCerrar.addActionListener(e -> PedidoView.actualizarEstadoPedido(p.codigo, ENTREGADO));

                btnRow.add(btnPrep);
                btnRow.add(btnListo);
                btnRow.add(btnCerrar);
                card.add(btnRow, BorderLayout.SOUTH);
            }

            grid.add(card);
        }
        grid.revalidate();
        grid.repaint();
    }

    private JButton crearBoton(String texto, Color fondo, Color letra, Color borde) {
        JButton b = new JButton(texto);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBackground(fondo);
        b.setForeground(letra);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borde, 1, false),
                BorderFactory.createEmptyBorder(8, 6, 8, 6)
        ));
        return b;
    }
}