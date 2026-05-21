package Vista;

import Controlador.Controlador;
import Modelo.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class VistaCaja extends JFrame {
    private Controlador ctrl;
    private JList<Pedido>         listaPedidos;
    private DefaultListModel<Pedido> modeloLista;
    private DefaultTableModel     modeloTabla;
    private JLabel lblTotal, lblMesa, lblMesero, lblTipo, lblCargo;
    private JComboBox<String> cmbMetodoPago;

    public VistaCaja(Controlador ctrl) {
        this.ctrl = ctrl;
        setTitle("Caja — Confirmar Pago");
        setSize(800, 560);
        setMinimumSize(new Dimension(700, 480));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(new Color(28, 36, 48));

        // ── Barra superior ──
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        topBar.setBackground(new Color(34, 139, 80));
        JLabel titulo = new JLabel("Confirmar Pago y Facturar");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16)); titulo.setForeground(Color.WHITE);
        topBar.add(titulo);

        // ── Split ──
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(280); split.setDividerSize(4);
        split.setBackground(new Color(28, 36, 48));

        // Panel izquierdo: lista pedidos
        JPanel leftPanel = new JPanel(new BorderLayout(0, 6));
        leftPanel.setBackground(new Color(36, 44, 60));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 6));

        JLabel tituloLista = new JLabel(" Pedidos Abiertos");
        tituloLista.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tituloLista.setForeground(new Color(100, 220, 140));
        tituloLista.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        modeloLista = new DefaultListModel<>();
        cargarPedidos();
        listaPedidos = new JList<>(modeloLista);
        listaPedidos.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        listaPedidos.setFixedCellHeight(40);
        listaPedidos.setBackground(new Color(44, 54, 72)); listaPedidos.setForeground(Color.WHITE);
        listaPedidos.setSelectionBackground(new Color(39, 174, 96));
        listaPedidos.setSelectionForeground(Color.WHITE);

        JScrollPane scrollLista = new JScrollPane(listaPedidos);
        scrollLista.setBorder(BorderFactory.createLineBorder(new Color(60, 80, 100)));

        JButton btnRefrescar = btnEstilo("Refrescar", new Color(52, 100, 180));
        btnRefrescar.addActionListener(e -> cargarPedidos());

        leftPanel.add(tituloLista, BorderLayout.NORTH);
        leftPanel.add(scrollLista, BorderLayout.CENTER);
        leftPanel.add(btnRefrescar, BorderLayout.SOUTH);

        // Panel derecho: detalle + pago
        JPanel rightPanel = new JPanel(new BorderLayout(0, 8));
        rightPanel.setBackground(new Color(28, 36, 48));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(12, 6, 12, 12));

        // Info card
        JPanel infoCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 6));
        infoCard.setBackground(new Color(40, 50, 72));
        infoCard.setBorder(BorderFactory.createLineBorder(new Color(60, 80, 120), 1, true));
        lblMesa   = infoLbl("Mesa: —");
        lblMesero = infoLbl("Mesero: —");
        lblTipo   = infoLbl("Tipo: —");
        lblCargo  = infoLbl("");
        infoCard.add(lblMesa); infoCard.add(sep());
        infoCard.add(lblMesero); infoCard.add(sep());
        infoCard.add(lblTipo); infoCard.add(lblCargo);

        // Tabla detalle
        String[] cols = {"Producto", "P. Unit.", "Cant.", "Subtotal"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modeloTabla);
        tabla.setRowHeight(30); tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setBackground(new Color(48, 58, 78)); tabla.setForeground(Color.WHITE);
        tabla.setGridColor(new Color(60, 72, 100));
        tabla.setSelectionBackground(new Color(52, 130, 100));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.getTableHeader().setBackground(new Color(34, 139, 80));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(160);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(90);
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (!sel) { c.setBackground(row % 2 == 0 ? new Color(48, 58, 78) : new Color(42, 52, 70)); c.setForeground(Color.WHITE); }
                return c;
            }
        });
        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createLineBorder(new Color(60, 80, 100)));

        // Panel de pago
        JPanel pagoPanel = new JPanel(new BorderLayout(8, 6));
        pagoPanel.setBackground(new Color(36, 52, 44));
        pagoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(39, 174, 96), 1, true),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        lblTotal = new JLabel("Total:  $0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotal.setForeground(new Color(46, 213, 115));

        JPanel metodoBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        metodoBtns.setOpaque(false);
        JLabel lblMetodo = new JLabel("Método de pago:");
        lblMetodo.setForeground(new Color(160, 220, 180));
        lblMetodo.setFont(new Font("Segoe UI", Font.BOLD, 13));

        cmbMetodoPago = new JComboBox<>();
        ctrl.getMediosPago().forEach(m -> cmbMetodoPago.addItem(m));
        cmbMetodoPago.setPreferredSize(new Dimension(170, 32));
        cmbMetodoPago.setBackground(new Color(50, 70, 58)); cmbMetodoPago.setForeground(Color.WHITE);
        cmbMetodoPago.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton btnConfirmar = btnEstilo("Confirmar Pago", new Color(39, 174, 96));
        btnConfirmar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnConfirmar.setPreferredSize(new Dimension(200, 38));

        metodoBtns.add(lblMetodo); metodoBtns.add(cmbMetodoPago);
        metodoBtns.add(Box.createHorizontalStrut(10)); metodoBtns.add(btnConfirmar);

        pagoPanel.add(lblTotal, BorderLayout.NORTH);
        pagoPanel.add(metodoBtns, BorderLayout.CENTER);

        JPanel centerRight = new JPanel(new BorderLayout(0, 6));
        centerRight.setOpaque(false);
        centerRight.add(infoCard, BorderLayout.NORTH);
        centerRight.add(scrollTabla, BorderLayout.CENTER);
        centerRight.add(pagoPanel, BorderLayout.SOUTH);
        rightPanel.add(centerRight, BorderLayout.CENTER);

        split.setLeftComponent(leftPanel);
        split.setRightComponent(rightPanel);
        root.add(topBar, BorderLayout.NORTH);
        root.add(split, BorderLayout.CENTER);
        add(root);

        // ── Acciones ──
        listaPedidos.addListSelectionListener(e -> {
            Pedido sel = listaPedidos.getSelectedValue();
            if (sel != null) {
                lblMesa.setText("Mesa: " + sel.getMesa().getNumero());
                lblMesero.setText("Mesero: " + sel.getMesero().getNombre());
                boolean llevar = "PARA_LLEVAR".equals(sel.getTipoServicio());
                lblTipo.setText("Tipo: " + (llevar ? "Para Llevar" : "En Mesa"));
                lblTipo.setForeground(llevar ? new Color(255, 200, 80) : new Color(100, 220, 140));
                if (llevar) {
                    lblCargo.setText("  (+$" + String.format("%,.0f", Pedido.CARGO_DESECHABLE) + " desechable)");
                    lblCargo.setForeground(new Color(255, 180, 60));
                } else {
                    lblCargo.setText("");
                }
                modeloTabla.setRowCount(0);
                for (ItemPedido item : sel.getItems()) {
                    modeloTabla.addRow(new Object[]{
                        item.getProducto().getNombre(),
                        "$" + String.format("%,.0f", item.getProducto().getPrecio()),
                        item.getCantidad(),
                        "$" + String.format("%,.0f", item.getSubtotal())
                    });
                }
                if (llevar) {
                    modeloTabla.addRow(new Object[]{"── Cargo desechable ──", "", "",
                        "$" + String.format("%,.0f", Pedido.CARGO_DESECHABLE)});
                }
                lblTotal.setText("Total:  $" + String.format("%,.0f", sel.calcularTotal()));
            }
        });

        btnConfirmar.addActionListener(e -> {
            Pedido sel = listaPedidos.getSelectedValue();
            if (sel == null) { JOptionPane.showMessageDialog(this, "Selecciona un pedido.", "Sin pedido", JOptionPane.WARNING_MESSAGE); return; }
            if (sel.getItems().isEmpty()) { JOptionPane.showMessageDialog(this, "Este pedido no tiene ítems.", "Vacío", JOptionPane.WARNING_MESSAGE); return; }
            String metodo = (String) cmbMetodoPago.getSelectedItem();
            Factura factura = ctrl.confirmarPago(sel, metodo);
            cargarPedidos();
            modeloTabla.setRowCount(0);
            lblTotal.setText("Total:  $0"); lblMesa.setText("Mesa: —"); lblMesero.setText("Mesero: —");
            lblTipo.setText("Tipo: —"); lblCargo.setText("");
            new VistaFactura(factura).setVisible(true);
        });
    }

    private void cargarPedidos() {
        modeloLista.clear();
        for (Pedido p : ctrl.getPedidosAbiertos()) modeloLista.addElement(p);
    }

    private JButton btnEstilo(String texto, Color color) {
        JButton b = new JButton(texto); b.setBackground(color); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12)); b.setFocusPainted(false);
        b.setBorderPainted(false); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); return b;
    }
    private JLabel infoLbl(String t) {
        JLabel l = new JLabel(t); l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(new Color(160, 220, 200)); return l;
    }
    private JSeparator sep() { return new JSeparator(JSeparator.VERTICAL); }
}
