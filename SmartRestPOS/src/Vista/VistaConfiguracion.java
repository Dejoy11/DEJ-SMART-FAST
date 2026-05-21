package Vista;

import Controlador.Controlador;
import Modelo.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.nio.file.*;
import java.util.List;

public class VistaConfiguracion extends JFrame {
    private Controlador ctrl;
    private JTabbedPane tabs;

    public VistaConfiguracion(Controlador ctrl) {
        this.ctrl = ctrl;
        setTitle("Configuración — DEJ-SMART FAST");
        setSize(700, 580);
        setMinimumSize(new Dimension(600, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Pedir autenticación
        if (!autenticar()) {
            dispose();
            return;
        }
        initUI();
    }

    private boolean autenticar() {
        JPanel authPanel = new JPanel(new GridBagLayout());
        authPanel.setBackground(new Color(22, 28, 50));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("Acceso de Administrador", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(new Color(100, 190, 255));

        JTextField txtUser = new JTextField(18);
        JPasswordField txtPass = new JPasswordField(18);
        estiloCampo(txtUser); estiloCampo(txtPass);

        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; authPanel.add(titulo, g);
        g.gridy = 1; g.gridwidth = 1; g.gridx = 0;
        JLabel lu = lbl("Usuario:"); authPanel.add(lu, g);
        g.gridx = 1; authPanel.add(txtUser, g);
        g.gridy = 2; g.gridx = 0;
        JLabel lp = lbl("Contraseña:"); authPanel.add(lp, g);
        g.gridx = 1; authPanel.add(txtPass, g);

        int r = JOptionPane.showConfirmDialog(null, authPanel,
                "Autenticación", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return false;
        if (!ctrl.autenticarAdmin(txtUser.getText(), new String(txtPass.getPassword()))) {
            JOptionPane.showMessageDialog(null, "Usuario o contraseña incorrectos.",
                    "Acceso denegado", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(18, 22, 38));

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        header.setBackground(new Color(55, 40, 110));
        JLabel titulo = new JLabel("Panel de Configuración");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titulo.setForeground(Color.WHITE);
        header.add(titulo);

        // Tabs
        tabs = new JTabbedPane();
        tabs.setBackground(new Color(28, 34, 58));
        tabs.setForeground(Color.WHITE);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));

        tabs.addTab("Admin",          buildTabAdmin());
        tabs.addTab("Meseros",         buildTabMeseros());
        tabs.addTab("Comidas",         buildTabProductos("COMIDA"));
        tabs.addTab("Bebidas",         buildTabProductos("BEBIDA"));
        tabs.addTab("Medios de Pago",  buildTabMediosPago());
        tabs.addTab("Precios",         buildTabPrecios());

        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        add(root);
    }

    // ── Tab Admin ──────────────────────────────────────────────
    private JPanel buildTabAdmin() {
        JPanel p = tabPanel();
        p.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 12, 10, 12); g.fill = GridBagConstraints.HORIZONTAL;

        JLabel t = new JLabel("Cambiar credenciales del responsable");
        t.setFont(new Font("Segoe UI", Font.BOLD, 14)); t.setForeground(new Color(180, 160, 255));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; p.add(t, g);

        JTextField txtUser = new JTextField(ctrl.getUsuarioAdmin(), 20); estiloCampo(txtUser);
        JPasswordField txtPass = new JPasswordField(20); estiloCampo(txtPass);
        JPasswordField txtPass2 = new JPasswordField(20); estiloCampo(txtPass2);

        g.gridwidth = 1; g.gridy = 1; g.gridx = 0; p.add(lbl("Nuevo usuario:"), g);
        g.gridx = 1; p.add(txtUser, g);
        g.gridy = 2; g.gridx = 0; p.add(lbl("Nueva contraseña:"), g);
        g.gridx = 1; p.add(txtPass, g);
        g.gridy = 3; g.gridx = 0; p.add(lbl("Confirmar contraseña:"), g);
        g.gridx = 1; p.add(txtPass2, g);

        JButton btn = boton("Guardar cambios", new Color(55, 40, 110));
        g.gridy = 4; g.gridx = 0; g.gridwidth = 2; p.add(btn, g);

        btn.addActionListener(e -> {
            String u = txtUser.getText().trim();
            String p1 = new String(txtPass.getPassword());
            String p2 = new String(txtPass2.getPassword());
            if (u.isEmpty() || p1.isEmpty()) { msg("Completa todos los campos."); return; }
            if (!p1.equals(p2)) { msg("Las contraseñas no coinciden."); return; }
            ctrl.setCredencialesAdmin(u, p1);
            msg("Credenciales actualizadas correctamente.");
        });
        return p;
    }

    // ── Tab Meseros ────────────────────────────────────────────
    private JPanel buildTabMeseros() {
        JPanel p = tabPanel();
        p.setLayout(new BorderLayout(10, 10));

        DefaultListModel<Mesero> model = new DefaultListModel<>();
        ctrl.getMeseros().forEach(model::addElement);
        JList<Mesero> lista = listaEstilo(model);

        JTextField txtNombre = new JTextField(); estiloCampo(txtNombre);
        JButton btnAgregar = boton("+ Agregar Mesero", new Color(30, 130, 70));
        JButton btnEliminar = boton("− Eliminar Seleccionado", new Color(150, 40, 40));

        JPanel addPanel = new JPanel(new BorderLayout(6, 0));
        addPanel.setOpaque(false);
        addPanel.add(txtNombre, BorderLayout.CENTER);
        addPanel.add(btnAgregar, BorderLayout.EAST);

        btnAgregar.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            if (nombre.isEmpty()) { msg("Escribe el nombre del mesero."); return; }
            ctrl.agregarMesero(nombre);
            model.addElement(ctrl.getMeseros().get(ctrl.getMeseros().size() - 1));
            txtNombre.setText("");
        });

        btnEliminar.addActionListener(e -> {
            Mesero sel = lista.getSelectedValue();
            if (sel == null) { msg("Selecciona un mesero."); return; }
            ctrl.eliminarMesero(sel);
            model.removeElement(sel);
        });

        p.add(new JScrollPane(lista), BorderLayout.CENTER);
        JPanel south = new JPanel(new GridLayout(2, 1, 0, 6)); south.setOpaque(false);
        south.add(addPanel); south.add(btnEliminar);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    // ── Tab Productos (comida o bebida) ───────────────────────
    private JPanel buildTabProductos(String categoria) {
        JPanel p = tabPanel();
        p.setLayout(new BorderLayout(10, 10));

        DefaultListModel<Producto> model = new DefaultListModel<>();
        ctrl.getProductosPorCategoria(categoria).forEach(model::addElement);
        JList<Producto> lista = listaEstilo(model);

        JTextField txtNombre = new JTextField(); estiloCampo(txtNombre);
        JTextField txtPrecio = new JTextField(); estiloCampo(txtPrecio);
        JTextField txtImg    = new JTextField(); estiloCampo(txtImg);
        txtImg.setToolTipText("URL de imagen o ruta local");

        JButton btnImg = boton("Subir PNG", new Color(50, 80, 160));
        btnImg.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Imágenes PNG/JPG", "png", "jpg", "jpeg"));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                txtImg.setText(fc.getSelectedFile().toURI().toString());
            }
        });

        JButton btnAgregar  = boton("+ Agregar", new Color(30, 130, 70));
        JButton btnEliminar = boton("− Eliminar", new Color(150, 40, 40));

        btnAgregar.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            String precioStr = txtPrecio.getText().trim();
            if (nombre.isEmpty() || precioStr.isEmpty()) { msg("Nombre y precio son obligatorios."); return; }
            try {
                double precio = Double.parseDouble(precioStr.replace(",", ""));
                ctrl.agregarProducto(nombre, precio, categoria, txtImg.getText().trim());
                List<Producto> prod = ctrl.getProductosPorCategoria(categoria);
                model.addElement(prod.get(prod.size() - 1));
                txtNombre.setText(""); txtPrecio.setText(""); txtImg.setText("");
            } catch (NumberFormatException ex) { msg("Precio inválido."); }
        });

        btnEliminar.addActionListener(e -> {
            Producto sel = lista.getSelectedValue();
            if (sel == null) { msg("Selecciona un producto."); return; }
            ctrl.eliminarProducto(sel);
            model.removeElement(sel);
        });

        JPanel form = new JPanel(new GridLayout(4, 2, 6, 6)); form.setOpaque(false);
        form.add(lbl("Nombre:")); form.add(txtNombre);
        form.add(lbl("Precio ($):")); form.add(txtPrecio);
        JPanel imgRow = new JPanel(new BorderLayout(4, 0)); imgRow.setOpaque(false);
        imgRow.add(txtImg, BorderLayout.CENTER); imgRow.add(btnImg, BorderLayout.EAST);
        form.add(lbl("Imagen (URL/PNG):")); form.add(imgRow);
        form.add(btnAgregar); form.add(btnEliminar);

        p.add(new JScrollPane(lista), BorderLayout.CENTER);
        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    // ── Tab Medios de Pago ────────────────────────────────────
    private JPanel buildTabMediosPago() {
        JPanel p = tabPanel();
        p.setLayout(new BorderLayout(10, 10));

        DefaultListModel<String> model = new DefaultListModel<>();
        ctrl.getMediosPago().forEach(model::addElement);
        JList<String> lista = listaEstilo(model);

        JTextField txtMedio = new JTextField(); estiloCampo(txtMedio);
        JButton btnAgregar  = boton("+ Agregar", new Color(30, 130, 70));
        JButton btnEliminar = boton("− Eliminar", new Color(150, 40, 40));

        btnAgregar.addActionListener(e -> {
            String m = txtMedio.getText().trim();
            if (m.isEmpty()) return;
            ctrl.agregarMedioPago(m);
            model.addElement(m);
            txtMedio.setText("");
        });
        btnEliminar.addActionListener(e -> {
            String sel = lista.getSelectedValue();
            if (sel == null) return;
            ctrl.eliminarMedioPago(sel);
            model.removeElement(sel);
        });

        JPanel south = new JPanel(new GridLayout(2, 1, 0, 6)); south.setOpaque(false);
        JPanel addRow = new JPanel(new BorderLayout(6, 0)); addRow.setOpaque(false);
        addRow.add(txtMedio, BorderLayout.CENTER); addRow.add(btnAgregar, BorderLayout.EAST);
        south.add(addRow); south.add(btnEliminar);

        p.add(new JScrollPane(lista), BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    // ── Tab Precios ───────────────────────────────────────────
    private JPanel buildTabPrecios() {
        JPanel p = tabPanel();
        p.setLayout(new BorderLayout(10, 10));

        String[] cols = {"ID", "Nombre", "Categoría", "Precio Actual"};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Producto prod : ctrl.getProductos()) {
            model.addRow(new Object[]{prod.getId(), prod.getNombre(), prod.getCategoria(),
                    "$" + String.format(",.0f", prod.getPrecio())});
        }
        JTable tabla = new JTable(model);
        tabla.setRowHeight(28); tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setBackground(new Color(36, 42, 62)); tabla.setForeground(Color.WHITE);
        tabla.getTableHeader().setBackground(new Color(55, 40, 110));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.setSelectionBackground(new Color(80, 60, 160));

        JTextField txtNuevoPrecio = new JTextField(); estiloCampo(txtNuevoPrecio);
        JButton btnActualizar = boton("Actualizar Precio", new Color(55, 40, 110));

        btnActualizar.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row < 0) { msg("Selecciona un producto."); return; }
            try {
                double nuevoPrecio = Double.parseDouble(txtNuevoPrecio.getText().trim().replace(",", ""));
                int id = (int) model.getValueAt(row, 0);
                for (Producto prod : ctrl.getProductos()) {
                    if (prod.getId() == id) {
                        ctrl.actualizarPrecioProducto(prod, nuevoPrecio);
                        model.setValueAt("$" + String.format(",.0f", nuevoPrecio), row, 3);
                        msg("Precio actualizado.");
                        break;
                    }
                }
            } catch (NumberFormatException ex) { msg("Precio inválido."); }
        });

        JPanel south = new JPanel(new BorderLayout(8, 0)); south.setOpaque(false);
        south.add(lbl("Nuevo precio ($):"), BorderLayout.WEST);
        south.add(txtNuevoPrecio, BorderLayout.CENTER);
        south.add(btnActualizar, BorderLayout.EAST);

        p.add(new JScrollPane(tabla), BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    // ── Helpers ───────────────────────────────────────────────
    private JPanel tabPanel() {
        JPanel p = new JPanel();
        p.setBackground(new Color(24, 30, 50));
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        return p;
    }
    private <T> JList<T> listaEstilo(DefaultListModel<T> model) {
        JList<T> list = new JList<>(model);
        list.setBackground(new Color(36, 42, 62)); list.setForeground(Color.WHITE);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 13)); list.setFixedCellHeight(32);
        list.setSelectionBackground(new Color(80, 60, 160));
        return list;
    }
    private JLabel lbl(String t) {
        JLabel l = new JLabel(t); l.setForeground(new Color(170, 190, 230));
        l.setFont(new Font("Segoe UI", Font.BOLD, 12)); return l;
    }
    private JButton boton(String t, Color c) {
        JButton b = new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12)); b.setFocusPainted(false);
        b.setBorderPainted(false); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(b.getPreferredSize().width + 16, 34)); return b;
    }
    private void estiloCampo(JTextField f) {
        f.setBackground(new Color(44, 52, 80)); f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE); f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 100, 180)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }
    private void msg(String m) {
        JOptionPane.showMessageDialog(this, m, "Configuración", JOptionPane.INFORMATION_MESSAGE);
    }
}
