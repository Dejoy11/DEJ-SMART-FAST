package Vista;

import Controlador.Controlador;
import Modelo.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class VistaMesero extends JFrame {
    private Controlador ctrl;
    private Pedido pedidoActual;

    private JComboBox<Mesero> cmbMesero;
    private JComboBox<Mesa>   cmbMesa;
    private JSpinner spnCantidad;
    private JTextField txtObservaciones;
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JLabel lblTotal;
    private JLabel lblProductoSel;
    private JLabel lblTipoServicio;

    // Radio buttons para tipo de servicio
    private JRadioButton rdServir;
    private JRadioButton rdLlevar;

    private Producto productoSeleccionado = null;
    private Map<Integer, ImageIcon> cacheImagenes = new HashMap<>();

    public VistaMesero(Controlador ctrl) {
        this.ctrl = ctrl;
        setTitle("Registrar Pedido");
        setSize(1050, 680);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximizar al abrir
        initUI();
        cargarImagenesAsync();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(new Color(28, 32, 48));

        // ====== BARRA SUPERIOR ======
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 8));
        topBar.setBackground(new Color(44, 62, 140));
        topBar.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        JLabel logo = new JLabel("DEJ-SMART FAST — Mesero");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        logo.setForeground(Color.WHITE);

        cmbMesero = new JComboBox<>();
        for (Mesero m : ctrl.getMeseros()) cmbMesero.addItem(m);
        cmbMesero.setPreferredSize(new Dimension(160, 30));

        cmbMesa = new JComboBox<>();
        for (Mesa m : ctrl.getMesas()) if (!m.isOcupada()) cmbMesa.addItem(m);
        cmbMesa.setPreferredSize(new Dimension(110, 30));

        // ── Tipo de Servicio ──
        rdServir = new JRadioButton("Servir en Mesa");
        rdLlevar = new JRadioButton("Para Llevar (+$1.000 desechable)");
        rdServir.setForeground(Color.WHITE); rdServir.setOpaque(false); rdServir.setSelected(true);
        rdLlevar.setForeground(new Color(255, 200, 100)); rdLlevar.setOpaque(false);
        rdServir.setFont(new Font("Segoe UI", Font.BOLD, 12));
        rdLlevar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        ButtonGroup bgTipo = new ButtonGroup();
        bgTipo.add(rdServir); bgTipo.add(rdLlevar);

        JButton btnNuevo = btnEstilo("Nuevo Pedido", new Color(46, 204, 113));

        topBar.add(logo);
        topBar.add(Box.createHorizontalStrut(10));
        topBar.add(lbl("Mesero:")); topBar.add(cmbMesero);
        topBar.add(lbl("Mesa:"));   topBar.add(cmbMesa);
        topBar.add(new JSeparator(JSeparator.VERTICAL));
        topBar.add(rdServir); topBar.add(rdLlevar);
        topBar.add(btnNuevo);

        // ====== SPLIT ======
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(580);
        split.setDividerSize(4);
        split.setBackground(new Color(28, 32, 48));
        split.setResizeWeight(0.55);

        // ── MENÚ TABS (Comida / Bebida) ──
        JTabbedPane menuTabs = new JTabbedPane();
        menuTabs.setBackground(new Color(28, 32, 48));
        menuTabs.setForeground(Color.WHITE);
        menuTabs.setFont(new Font("Segoe UI", Font.BOLD, 12));

        menuTabs.addTab("Comidas", crearGridProductos("COMIDA"));
        menuTabs.addTab("Bebidas", crearGridProductos("BEBIDA"));

        JPanel menuPanel = new JPanel(new BorderLayout(0, 8));
        menuPanel.setBackground(new Color(28, 32, 48));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 6));
        JLabel tituloMenu = new JLabel(" Menú", SwingConstants.LEFT);
        tituloMenu.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tituloMenu.setForeground(new Color(180, 200, 255));
        menuPanel.add(tituloMenu, BorderLayout.NORTH);
        menuPanel.add(menuTabs, BorderLayout.CENTER);

        // ── PEDIDO ACTUAL ──
        JPanel pedidoPanel = new JPanel(new BorderLayout(0, 8));
        pedidoPanel.setBackground(new Color(36, 40, 58));
        pedidoPanel.setBorder(BorderFactory.createEmptyBorder(10, 6, 10, 10));

        JLabel tituloPedido = new JLabel(" Pedido Actual", SwingConstants.LEFT);
        tituloPedido.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tituloPedido.setForeground(new Color(100, 220, 140));

        // Indicador tipo servicio en pedido
        lblTipoServicio = new JLabel("Servir en Mesa");
        lblTipoServicio.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTipoServicio.setForeground(new Color(100, 200, 100));
        lblTipoServicio.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 140, 60), 1, true),
            BorderFactory.createEmptyBorder(3, 8, 3, 8)));

        JPanel headerPedido = new JPanel(new BorderLayout());
        headerPedido.setOpaque(false);
        headerPedido.add(tituloPedido, BorderLayout.WEST);
        headerPedido.add(lblTipoServicio, BorderLayout.EAST);

        // Tabla de items
        String[] cols = {"Producto", "P. Unit.", "Cant.", "Subtotal"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(30);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setBackground(new Color(48, 54, 72)); tabla.setForeground(Color.WHITE);
        tabla.setSelectionBackground(new Color(80, 120, 200));
        tabla.setGridColor(new Color(60, 65, 90));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.getTableHeader().setBackground(new Color(44, 62, 140));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(70);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(80);
        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createLineBorder(new Color(60, 70, 100)));
        scrollTabla.getViewport().setBackground(new Color(48, 54, 72));

        // Selección activa
        lblProductoSel = new JLabel("  Toca una tarjeta del menú para seleccionar");
        lblProductoSel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblProductoSel.setForeground(new Color(160, 170, 200));
        lblProductoSel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        // Panel agregar
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        addPanel.setBackground(new Color(44, 50, 72));
        addPanel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        spnCantidad.setPreferredSize(new Dimension(65, 30));
        ((JSpinner.DefaultEditor) spnCantidad.getEditor()).getTextField()
                .setBackground(new Color(60, 70, 100));
        ((JSpinner.DefaultEditor) spnCantidad.getEditor()).getTextField()
                .setForeground(Color.WHITE);

        JButton btnAgregar  = btnEstilo("Agregar al pedido", new Color(52, 152, 219));
        JButton btnEliminar = btnEstilo("Quitar ítem", new Color(192, 57, 43));

        addPanel.add(lbl("Cantidad:")); addPanel.add(spnCantidad);
        addPanel.add(btnAgregar); addPanel.add(btnEliminar);

        // Observaciones + Total + Guardar
        JPanel bottomPanel = new JPanel(new BorderLayout(6, 6));
        bottomPanel.setBackground(new Color(36, 40, 58));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        JPanel obsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        obsRow.setOpaque(false);
        txtObservaciones = new JTextField(22);
        txtObservaciones.setBackground(new Color(55, 62, 88));
        txtObservaciones.setForeground(Color.WHITE); txtObservaciones.setCaretColor(Color.WHITE);
        txtObservaciones.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 100, 160)),
            BorderFactory.createEmptyBorder(3, 6, 3, 6)));
        obsRow.add(lbl("Observaciones:")); obsRow.add(txtObservaciones);

        JPanel totalRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        totalRow.setOpaque(false);
        lblTotal = new JLabel("TOTAL:  $0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTotal.setForeground(new Color(46, 213, 115));

        JButton btnGuardar = btnEstilo("Guardar Pedido", new Color(39, 174, 96));
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnGuardar.setPreferredSize(new Dimension(190, 38));

        totalRow.add(lblTotal); totalRow.add(btnGuardar);
        bottomPanel.add(obsRow, BorderLayout.NORTH);
        bottomPanel.add(totalRow, BorderLayout.SOUTH);

        JPanel centerRight = new JPanel(new BorderLayout(0, 4));
        centerRight.setOpaque(false);
        centerRight.add(lblProductoSel, BorderLayout.NORTH);
        centerRight.add(scrollTabla, BorderLayout.CENTER);
        centerRight.add(addPanel, BorderLayout.SOUTH);

        pedidoPanel.add(headerPedido, BorderLayout.NORTH);
        pedidoPanel.add(centerRight, BorderLayout.CENTER);
        pedidoPanel.add(bottomPanel, BorderLayout.SOUTH);

        split.setLeftComponent(menuPanel);
        split.setRightComponent(pedidoPanel);

        main.add(topBar, BorderLayout.NORTH);
        main.add(split, BorderLayout.CENTER);
        add(main);

        // ====== ACCIONES ======
        rdServir.addActionListener(e -> actualizarLabelTipo());
        rdLlevar.addActionListener(e -> actualizarLabelTipo());

        btnNuevo.addActionListener(e -> {
            if (cmbMesa.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this, "No hay mesas disponibles."); return;
            }
            Mesero mesero = (Mesero) cmbMesero.getSelectedItem();
            Mesa   mesa   = (Mesa)   cmbMesa.getSelectedItem();
            pedidoActual  = ctrl.crearPedido(mesero, mesa);
            // Aplicar tipo de servicio
            String tipo = rdLlevar.isSelected() ? "PARA_LLEVAR" : "SERVIR_EN_MESA";
            pedidoActual.setTipoServicio(tipo);
            modeloTabla.setRowCount(0);
            actualizarTotal();
            JOptionPane.showMessageDialog(this,
                "Pedido #" + pedidoActual.getId() + " creado\n" + mesa +
                " — Mesero: " + mesero.getNombre() +
                "\nTipo: " + (rdLlevar.isSelected() ? "Para Llevar (desechable +$1.000)" : "Servir en Mesa"));
        });

        btnAgregar.addActionListener(e -> {
            if (pedidoActual == null) { JOptionPane.showMessageDialog(this, "Primero crea un pedido."); return; }
            if (productoSeleccionado == null) { JOptionPane.showMessageDialog(this, "Selecciona un producto del menú."); return; }
            int cant = (int) spnCantidad.getValue();
            ctrl.agregarProductoAPedido(pedidoActual, productoSeleccionado, cant);
            refrescarTabla();
            // 4. Reiniciar contador al agregar
            spnCantidad.setValue(1);
        });

        btnEliminar.addActionListener(e -> {
            if (pedidoActual == null) return;
            int row = tabla.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Selecciona un ítem."); return; }
            ctrl.eliminarItemDePedido(pedidoActual, row);
            refrescarTabla();
        });

        btnGuardar.addActionListener(e -> {
            if (pedidoActual == null || pedidoActual.getItems().isEmpty()) {
                JOptionPane.showMessageDialog(this, "El pedido está vacío."); return;
            }
            pedidoActual.setObservaciones(txtObservaciones.getText());
            JOptionPane.showMessageDialog(this,
                "Pedido #" + pedidoActual.getId() + " guardado.\nTotal: $" +
                String.format("%,.0f", pedidoActual.calcularTotal()));
            dispose();
        });
    }

    private void actualizarLabelTipo() {
        if (rdLlevar.isSelected()) {
            lblTipoServicio.setText("Para Llevar (+$1.000)");
            lblTipoServicio.setForeground(new Color(255, 200, 80));
        } else {
            lblTipoServicio.setText("Servir en Mesa");
            lblTipoServicio.setForeground(new Color(100, 200, 100));
        }
        if (pedidoActual != null) {
            pedidoActual.setTipoServicio(rdLlevar.isSelected() ? "PARA_LLEVAR" : "SERVIR_EN_MESA");
            actualizarTotal();
        }
    }

    private JScrollPane crearGridProductos(String categoria) {
        JPanel grid = new JPanel(new GridLayout(0, 3, 8, 8));
        grid.setBackground(new Color(28, 32, 48));
        grid.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        grid.setName("grid_" + categoria);

        for (Producto p : ctrl.getProductosPorCategoria(categoria)) {
            grid.add(crearTarjeta(p));
        }
        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(28, 32, 48));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel crearTarjeta(Producto p) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(new Color(44, 50, 72));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 80, 120), 1, true),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel imgLabel = new JLabel(p.getNombre().substring(0, 1), SwingConstants.CENTER);
        imgLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        imgLabel.setForeground(new Color(160, 180, 220));
        imgLabel.setPreferredSize(new Dimension(90, 80));
        imgLabel.setName("img_" + p.getId());
        imgLabel.setOpaque(true);
        imgLabel.setBackground(new Color(36, 40, 58));

        JLabel nombre = new JLabel(p.getNombre(), SwingConstants.CENTER);
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 11));
        nombre.setForeground(Color.WHITE);

        JLabel precio = new JLabel("$" + String.format("%,.0f", p.getPrecio()), SwingConstants.CENTER);
        precio.setFont(new Font("Segoe UI", Font.BOLD, 13));
        precio.setForeground(new Color(46, 213, 115));

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        infoPanel.setOpaque(false);
        infoPanel.add(nombre); infoPanel.add(precio);

        card.add(imgLabel, BorderLayout.CENTER);
        card.add(infoPanel, BorderLayout.SOUTH);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            Color normal = new Color(44, 50, 72);
            Color hover  = new Color(60, 80, 130);
            Color activo = new Color(44, 90, 170);

            public void mouseClicked(java.awt.event.MouseEvent e) {
                productoSeleccionado = p;
                lblProductoSel.setText("Seleccionado: " + p.getNombre() +
                    "  —  $" + String.format("%,.0f", p.getPrecio()));
                lblProductoSel.setForeground(new Color(46, 213, 115));
                card.setBackground(activo);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(46, 213, 115), 2, true),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)));
            }
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (productoSeleccionado == null || productoSeleccionado.getId() != p.getId())
                    card.setBackground(hover);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (productoSeleccionado == null || productoSeleccionado.getId() != p.getId())
                    card.setBackground(normal);
            }
        });
        return card;
    }

    private void cargarImagenesAsync() {
        for (Producto p : ctrl.getProductos()) {
            if (p.getUrlImagen() == null || p.getUrlImagen().isEmpty()) continue;
            new Thread(() -> {
                try {
                    Image img;
                    if (p.getUrlImagen().startsWith("file:") || p.getUrlImagen().startsWith("/")) {
                        img = ImageIO.read(new File(p.getUrlImagen().replace("file://", "")));
                    } else {
                        img = ImageIO.read(new URL(p.getUrlImagen()));
                    }
                    if (img != null) {
                        Image scaled = img.getScaledInstance(90, 80, Image.SCALE_SMOOTH);
                        ImageIcon icon = new ImageIcon(scaled);
                        SwingUtilities.invokeLater(() -> actualizarIconoTarjeta(p.getId(), icon));
                    }
                } catch (Exception ignored) {}
            }).start();
        }
    }

    private void actualizarIconoTarjeta(int id, ImageIcon icon) {
        // Buscar en todas las pestañas del menú
        JTabbedPane menuTabs = buscarMenuTabs();
        if (menuTabs == null) return;
        for (int t = 0; t < menuTabs.getTabCount(); t++) {
            Component comp = menuTabs.getComponentAt(t);
            if (comp instanceof JScrollPane) {
                Component view = ((JScrollPane) comp).getViewport().getView();
                if (view instanceof JPanel) {
                    for (Component c : ((JPanel) view).getComponents()) {
                        if (c instanceof JPanel) {
                            for (Component cc : ((JPanel) c).getComponents()) {
                                if (cc instanceof JLabel && ("img_" + id).equals(cc.getName())) {
                                    JLabel lbl = (JLabel) cc;
                                    lbl.setIcon(icon); lbl.setText(null);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private JTabbedPane buscarMenuTabs() {
        try {
            JSplitPane split = (JSplitPane) ((JPanel) getContentPane().getComponent(0)).getComponent(1);
            JPanel menuPanel = (JPanel) split.getLeftComponent();
            return (JTabbedPane) menuPanel.getComponent(1);
        } catch (Exception e) { return null; }
    }

    private void refrescarTabla() {
        modeloTabla.setRowCount(0);
        for (ItemPedido item : pedidoActual.getItems()) {
            modeloTabla.addRow(new Object[]{
                item.getProducto().getNombre(),
                "$" + String.format("%,.0f", item.getProducto().getPrecio()),
                item.getCantidad(),
                "$" + String.format("%,.0f", item.getSubtotal())
            });
        }
        actualizarTotal();
    }

    private void actualizarTotal() {
        double total = pedidoActual != null ? pedidoActual.calcularTotal() : 0;
        String extra = (pedidoActual != null && pedidoActual.getCargoDesechable() > 0) ?
                " (incl. desechable)" : "";
        lblTotal.setText("TOTAL:  $" + String.format("%,.0f", total) + extra);
    }

    private JButton btnEstilo(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setBackground(color); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(b.getPreferredSize().width + 10, 32));
        return b;
    }

    private JLabel lbl(String t) {
        JLabel l = new JLabel(t); l.setForeground(new Color(180, 200, 240));
        l.setFont(new Font("Segoe UI", Font.BOLD, 12)); return l;
    }
}
