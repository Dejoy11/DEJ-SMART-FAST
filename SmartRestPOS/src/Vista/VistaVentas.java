package Vista;

import Controlador.Controlador;
import Modelo.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class VistaVentas extends JFrame {
    private Controlador ctrl;
    private DefaultTableModel modeloVentas;
    private DefaultTableModel modeloProductos;
    private JTextField txtBusqueda;
    private JLabel lblTotal, lblCantidad, lblPromedio;

    public VistaVentas(Controlador ctrl) {
        this.ctrl = ctrl;
        setTitle("Reporte de Ventas — DEJ-SMART FAST");
        setSize(900, 620);
        setMinimumSize(new Dimension(800, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(new Color(24, 28, 44));

        // ── Header ──
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        header.setBackground(new Color(160, 80, 15));
        JLabel titulo = new JLabel("Reporte de Ventas Diarias");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 17)); titulo.setForeground(Color.WHITE);
        header.add(titulo);

        // ── Tabs ──
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(new Color(24, 28, 44)); tabs.setForeground(Color.WHITE);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));

        tabs.addTab("Facturas del Día", buildTabFacturas());
        tabs.addTab("Inventario por Producto", buildTabInventario());
        tabs.addTab("Análisis de Ganancias", buildTabGanancias());

        // ── Resumen inferior ──
        JPanel resumen = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 8));
        resumen.setBackground(new Color(50, 30, 10));
        resumen.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(200, 100, 20)));

        lblCantidad = resumenLbl("Ventas: " + ctrl.getCantidadVentas());
        lblTotal    = resumenLbl("Total del día: $" + String.format("%,.0f", ctrl.getTotalVentasDiarias()));
        lblPromedio = resumenLbl("Promedio: $" + calcularPromedio());

        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotal.setForeground(new Color(46, 213, 115));

        resumen.add(lblCantidad); resumen.add(lblTotal); resumen.add(lblPromedio);

        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        root.add(resumen, BorderLayout.SOUTH);
        add(root);
    }

    // ── Tab Facturas ──────────────────────────────────────────
    private JPanel buildTabFacturas() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(new Color(24, 28, 44));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Barra de búsqueda
        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);
        searchBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        JLabel lblBusq = new JLabel("Buscar:"); lblBusq.setForeground(new Color(200, 180, 120));
        lblBusq.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtBusqueda = new JTextField();
        txtBusqueda.setBackground(new Color(44, 52, 76)); txtBusqueda.setForeground(Color.WHITE);
        txtBusqueda.setCaretColor(Color.WHITE);
        txtBusqueda.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBusqueda.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(160, 100, 20)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        JButton btnBuscar = new JButton("Buscar"); estilo(btnBuscar, new Color(160, 80, 15));
        JButton btnLimpiar = new JButton("Ver Todo"); estilo(btnLimpiar, new Color(60, 80, 140));

        searchBar.add(lblBusq, BorderLayout.WEST);
        JPanel midSearch = new JPanel(new BorderLayout(6, 0)); midSearch.setOpaque(false);
        midSearch.add(txtBusqueda, BorderLayout.CENTER);
        JPanel btnSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0)); btnSearch.setOpaque(false);
        btnSearch.add(btnBuscar); btnSearch.add(btnLimpiar);
        midSearch.add(btnSearch, BorderLayout.EAST);
        searchBar.add(midSearch, BorderLayout.CENTER);

        // Tabla facturas
        String[] cols = {"#", "Mesa", "Mesero", "Tipo", "Método Pago", "Total", "Hora"};
        modeloVentas = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cargarFacturas(null);
        JTable tabla = crearTabla(modeloVentas, new Color(160, 80, 15));
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(100);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(100, 60, 10)));
        scroll.getViewport().setBackground(new Color(36, 42, 60));

        btnBuscar.addActionListener(e -> {
            String q = txtBusqueda.getText().trim();
            cargarFacturas(q.isEmpty() ? null : q);
        });
        txtBusqueda.addActionListener(e -> btnBuscar.doClick());
        btnLimpiar.addActionListener(e -> { txtBusqueda.setText(""); cargarFacturas(null); });

        p.add(searchBar, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void cargarFacturas(String filtro) {
        modeloVentas.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        for (Factura f : ctrl.getFacturas()) {
            boolean mostrar = filtro == null;
            if (!mostrar) {
                // Buscar en todos los campos
                String fl = filtro.toLowerCase();
                mostrar = f.getPedido().getMesero().getNombre().toLowerCase().contains(fl) ||
                          f.getMetodoPago().toLowerCase().contains(fl) ||
                          f.getPedido().getTipoServicio().toLowerCase().contains(fl) ||
                          String.valueOf(f.getPedido().getMesa().getNumero()).contains(fl);
                // Buscar en ítems del pedido
                if (!mostrar) {
                    for (ItemPedido item : f.getPedido().getItems()) {
                        if (item.getProducto().getNombre().toLowerCase().contains(fl)) {
                            mostrar = true; break;
                        }
                    }
                }
            }
            if (mostrar) {
                String tipo = "PARA_LLEVAR".equals(f.getPedido().getTipoServicio()) ?
                        "Para Llevar" : "En Mesa";
                modeloVentas.addRow(new Object[]{
                    "#" + f.getId(),
                    "Mesa " + f.getPedido().getMesa().getNumero(),
                    f.getPedido().getMesero().getNombre(),
                    tipo,
                    f.getMetodoPago(),
                    "$" + String.format("%,.0f", f.getTotal()),
                    f.getFechaHora().format(fmt)
                });
            }
        }
    }

    // ── Tab Inventario ────────────────────────────────────────
    private JPanel buildTabInventario() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(new Color(24, 28, 44));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Búsqueda inventario
        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);
        searchBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        JLabel lbl = new JLabel("Buscar producto:"); lbl.setForeground(new Color(160, 200, 160));
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JTextField txtBusq = new JTextField();
        txtBusq.setBackground(new Color(44, 52, 76)); txtBusq.setForeground(Color.WHITE);
        txtBusq.setCaretColor(Color.WHITE); txtBusq.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBusq.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 140, 80)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        JButton btnB = new JButton("Filtrar"); estilo(btnB, new Color(30, 130, 70));
        JButton btnAll = new JButton("Todos"); estilo(btnAll, new Color(60, 80, 140));

        searchBar.add(lbl, BorderLayout.WEST);
        JPanel mid = new JPanel(new BorderLayout(6, 0)); mid.setOpaque(false);
        mid.add(txtBusq, BorderLayout.CENTER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0)); btns.setOpaque(false);
        btns.add(btnB); btns.add(btnAll); mid.add(btns, BorderLayout.EAST);
        searchBar.add(mid, BorderLayout.CENTER);

        // Tabla inventario
        String[] cols = {"Producto", "Categoría", "Cant. Vendida", "Precio Unit.", "Ingreso Total"};
        modeloProductos = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cargarInventario(null);
        JTable tabla = crearTabla(modeloProductos, new Color(30, 130, 70));
        tabla.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(110);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(40, 120, 60)));
        scroll.getViewport().setBackground(new Color(36, 42, 60));

        btnB.addActionListener(e -> {
            String q = txtBusq.getText().trim();
            cargarInventario(q.isEmpty() ? null : q);
        });
        txtBusq.addActionListener(e -> btnB.doClick());
        btnAll.addActionListener(e -> { txtBusq.setText(""); cargarInventario(null); });

        p.add(searchBar, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void cargarInventario(String filtro) {
        modeloProductos.setRowCount(0);
        for (Producto prod : ctrl.getProductos()) {
            if (filtro != null && !prod.getNombre().toLowerCase().contains(filtro.toLowerCase())) continue;
            int cant = ctrl.getCantidadVendidaProducto(prod.getNombre());
            double ingreso = ctrl.getIngresoProducto(prod.getNombre());
            modeloProductos.addRow(new Object[]{
                prod.getNombre(), prod.getCategoria(), cant,
                "$" + String.format("%,.0f", prod.getPrecio()),
                "$" + String.format("%,.0f", ingreso)
            });
        }
    }

    // ── Tab Análisis Ganancias ────────────────────────────────
    private JPanel buildTabGanancias() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(new Color(24, 28, 44));
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Cálculos
        double totalVentas = ctrl.getTotalVentasDiarias();
        int numVentas = ctrl.getCantidadVentas();
        double promedio = numVentas > 0 ? totalVentas / numVentas : 0;

        // Producto más vendido
        String masVendido = "N/A"; int maxCant = 0;
        String menosVendido = "N/A"; int minCant = Integer.MAX_VALUE;
        for (Producto prod : ctrl.getProductos()) {
            int cant = ctrl.getCantidadVendidaProducto(prod.getNombre());
            if (cant > maxCant) { maxCant = cant; masVendido = prod.getNombre(); }
            if (cant > 0 && cant < minCant) { minCant = cant; menosVendido = prod.getNombre(); }
        }
        if (minCant == Integer.MAX_VALUE) menosVendido = "N/A";

        // Cards de métricas
        JPanel cardsPanel = new JPanel(new GridLayout(2, 3, 12, 12));
        cardsPanel.setOpaque(false);

        cardsPanel.add(metricCard("Total Ventas", "$" + String.format("%,.0f", totalVentas), new Color(30, 140, 80)));
        cardsPanel.add(metricCard("N° Transacciones", String.valueOf(numVentas), new Color(44, 80, 180)));
        cardsPanel.add(metricCard("Ticket Promedio", "$" + String.format("%,.0f", promedio), new Color(150, 90, 20)));
        cardsPanel.add(metricCard("Más Vendido", masVendido + " (" + maxCant + ")", new Color(20, 120, 100)));
        cardsPanel.add(metricCard("Menos Vendido", menosVendido + (minCant < Integer.MAX_VALUE ? " (" + minCant + ")" : ""), new Color(120, 50, 20)));

        // Cargo desechables
        double totalDesechables = 0;
        for (Factura f : ctrl.getFacturas()) totalDesechables += f.getPedido().getCargoDesechable();
        cardsPanel.add(metricCard("Cargos Desechables", "$" + String.format("%,.0f", totalDesechables), new Color(140, 100, 20)));

        // Tabla por método de pago
        Map<String, Double> porMetodo = new LinkedHashMap<>();
        for (Factura f : ctrl.getFacturas()) {
            porMetodo.merge(f.getMetodoPago(), f.getTotal(), Double::sum);
        }
        String[] cols = {"Método de Pago", "N° Ventas", "Total Recaudado", "% del Total"};
        DefaultTableModel mdl = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        Map<String, Long> conteoMetodo = new LinkedHashMap<>();
        for (Factura f : ctrl.getFacturas())
            conteoMetodo.merge(f.getMetodoPago(), 1L, Long::sum);
        for (Map.Entry<String, Double> e : porMetodo.entrySet()) {
            double pct = totalVentas > 0 ? e.getValue() / totalVentas * 100 : 0;
            mdl.addRow(new Object[]{e.getKey(), conteoMetodo.getOrDefault(e.getKey(), 0L),
                "$" + String.format("%,.0f", e.getValue()),
                String.format("%.1f%%", pct)});
        }
        JTable tbl = crearTabla(mdl, new Color(100, 60, 160));
        JScrollPane scroll = new JScrollPane(tbl);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(100, 60, 160)),
            " Desglose por Método de Pago",
            0, 0, new Font("Segoe UI", Font.BOLD, 12), new Color(180, 160, 220)));
        scroll.getViewport().setBackground(new Color(36, 42, 60));
        scroll.setPreferredSize(new Dimension(0, 180));

        p.add(cardsPanel, BorderLayout.CENTER);
        p.add(scroll, BorderLayout.SOUTH);
        return p;
    }

    private JPanel metricCard(String titulo, String valor, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color.darker().darker());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(color.darker());
                g2.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 14, 14);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitulo.setForeground(new Color(200, 210, 230));

        JLabel lblValor = new JLabel(valor, SwingConstants.CENTER);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblValor.setForeground(Color.WHITE);

        card.add(lblTitulo); card.add(lblValor);
        return card;
    }

    private JTable crearTabla(DefaultTableModel model, Color headerColor) {
        JTable t = new JTable(model);
        t.setRowHeight(28); t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setBackground(new Color(36, 42, 62)); t.setForeground(Color.WHITE);
        t.setGridColor(new Color(50, 60, 80)); t.setSelectionBackground(new Color(80, 60, 140));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.getTableHeader().setBackground(headerColor); t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setReorderingAllowed(false);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, sel, focus, row, col);
                if (!sel) { c.setBackground(row % 2 == 0 ? new Color(36, 42, 62) : new Color(30, 36, 54)); c.setForeground(Color.WHITE); }
                return c;
            }
        });
        return t;
    }

    private String calcularPromedio() {
        int n = ctrl.getCantidadVentas();
        if (n == 0) return "0";
        return String.format(""
                + "%,.0f", ctrl.getTotalVentasDiarias() / n);
    }

    private JLabel resumenLbl(String t) {
        JLabel l = new JLabel(t); l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l.setForeground(new Color(220, 180, 100)); return l;
    }
    private void estilo(JButton b, Color c) {
        b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12)); b.setFocusPainted(false);
        b.setBorderPainted(false); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
