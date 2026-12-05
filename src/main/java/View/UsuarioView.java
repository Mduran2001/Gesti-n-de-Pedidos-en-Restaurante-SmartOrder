package View;

import Controller.SesionController;
import Controller.UsuarioController;
import Controller.UsuarioController.RolItem;
import Controller.UsuarioController.UsuarioItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
/**
 * @author nacho
 */
public class UsuarioView extends JPanel {

    private final DefaultTableModel model;
    private final JTable table;
    private final JComboBox<RolItem> cmbRol = new JComboBox<>();
    private final JLabel lblEstado = new JLabel(" ");
    private final List<UsuarioItem> usuarios = new ArrayList<>();

    public UsuarioView() {
        setBackground(new Color(244, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        setLayout(new BorderLayout(0, 18));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Usuarios y Roles");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(new Color(23, 28, 38));

        JLabel sub = new JLabel("Selecciona un usuario, elige un rol y pulsa Asignar rol. Los registros nuevos entran como Mesero.");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sub.setForeground(new Color(100, 110, 128));

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(sub);
        header.add(titleBox, BorderLayout.WEST);

        JButton btnSync = new JButton("Actualizar");
        btnSync.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSync.setBackground(new Color(238, 242, 247));
        btnSync.setForeground(new Color(23, 28, 38));
        btnSync.setFocusPainted(false);
        btnSync.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 206, 216), 1, false),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        btnSync.addActionListener(e -> refrescar());
        header.add(btnSync, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        String[] cols = {"Usuario", "Correo", "Rol actual"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(38);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(224, 229, 236));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 229, 236), 1, false),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(224, 229, 236), 1, false));
        scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);

        cmbRol.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cmbRol.setPreferredSize(new Dimension(200, 38));
        cmbRol.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof RolItem r) {
                    setText(r.nombre());
                }
                return this;
            }
        });

        JButton btnAsignar = new JButton("Asignar rol");
        btnAsignar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnAsignar.setBackground(new Color(37, 99, 235));
        btnAsignar.setForeground(Color.WHITE);
        btnAsignar.setFocusPainted(false);
        btnAsignar.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        btnAsignar.addActionListener(e -> asignarRolSeleccionado());

        lblEstado.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblEstado.setForeground(new Color(100, 110, 128));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        acciones.setOpaque(false);
        JLabel lblNuevo = new JLabel("Nuevo rol:");
        lblNuevo.setFont(new Font("SansSerif", Font.BOLD, 13));
        acciones.add(lblNuevo);
        acciones.add(cmbRol);
        acciones.add(btnAsignar);
        acciones.add(lblEstado);

        add(acciones, BorderLayout.SOUTH);
    }

    private void asignarRolSeleccionado() {
        int fila = table.getSelectedRow();
        if (fila < 0 || fila >= usuarios.size()) {
            JOptionPane.showMessageDialog(this, "Selecciona un usuario de la tabla.");
            return;
        }
        RolItem rol = (RolItem) cmbRol.getSelectedItem();
        if (rol == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un rol.");
            return;
        }
        UsuarioItem u = usuarios.get(fila);
        try {
            String respuesta = SesionController.obtener()
                    .usuarios()
                    .asignarRol(u.idUsuario(), rol.idRol());
            JOptionPane.showMessageDialog(this, respuesta);
            refrescar();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo asignar el rol: " + ex.getMessage());
        }
    }

    public void refrescar() {
        model.setRowCount(0);
        usuarios.clear();
        cmbRol.removeAllItems();
        try {
            UsuarioController controller = SesionController.obtener().usuarios();
            List<RolItem> roles = controller.listarRoles();
            List<UsuarioItem> lista = controller.listarUsuarios();

            Map<Integer, String> nombresRol = new HashMap<>();
                        Set<String> nombresVistos = new HashSet<>();
            for (RolItem r : roles) {
                nombresRol.put(r.idRol(), r.nombre());
                if (nombresVistos.add(r.nombre().trim().toLowerCase())) {
                    cmbRol.addItem(r);
                }
            }

            for (UsuarioItem u : lista) {
                usuarios.add(u);
                String nombre = (u.nombre() + " " + u.apellido()).trim();
                String rol = nombresRol.getOrDefault(u.idRol(), "Rol #" + u.idRol());
                model.addRow(new Object[]{nombre, u.correo(), rol});
            }
            lblEstado.setText(lista.size() + " usuarios");
        } catch (IOException | RuntimeException ex) {
            lblEstado.setText("No se pudo cargar: " + ex.getMessage());
        }
    }
}