package Vista;

import Modelo.*;
import javax.swing.*;
import java.awt.*;
import java.awt.print.*;
import java.time.format.DateTimeFormatter;
import javax.swing.table.DefaultTableCellRenderer;

public class VistaFactura extends JFrame {

    public VistaFactura(Factura factura) {
        setTitle("Factura #" + factura.getId() + " — DEJ-SMART FAST");
        setSize(460, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        initUI(factura);
    }

    private void initUI(Factura f) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(240, 245, 255));

        // ===== ENCABEZADO =====
        JPanel header = new JPanel(new GridLayout(4, 1, 0, 2));
        header.setBackground(new Color(44, 62, 140));
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel titulo = new JLabel("DEJ-SMART FAST", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("FACTURA DE VENTA", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        subtitulo.setForeground(new Color(180, 210, 255));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm");
        JLabel fecha = new JLabel(f.getFechaHora().format(fmt), SwingConstants.CENTER);
        fecha.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        fecha.setForeground(new Color(200, 220, 255));

        JLabel numFact = new JLabel("N° " + String.format("%04d", f.getId()), SwingConstants.CENTER);
        numFact.setFont(new Font("Segoe UI", Font.BOLD, 13));
        numFact.setForeground(new Color(255, 220, 100));

        header.add(titulo);
        header.add(subtitulo);
        header.add(fecha);
        header.add(numFact);

        // ===== INFO MESA / MESERO =====
        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 6, 6));
        infoPanel.setBackground(new Color(220, 230, 255));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        infoPanel.add(infoLbl("Mesa:", true));
        infoPanel.add(infoLbl("Mesa " + f.getPedido().getMesa().getNumero(), false));
        infoPanel.add(infoLbl("Mesero:", true));
        infoPanel.add(infoLbl(f.getPedido().getMesero().getNombre(), false));

        // ===== TABLA DE ITEMS =====
        String[] cols = {"Producto", "Cant.", "P. Unit.", "Subtotal"};
        Object[][] data = new Object[f.getPedido().getItems().size()][4];
        int idx = 0;
        for (ItemPedido item : f.getPedido().getItems()) {
            data[idx][0] = item.getProducto().getNombre();
            data[idx][1] = item.getCantidad();
            data[idx][2] = "$" + String.format("%,.0f", item.getProducto().getPrecio());
            data[idx][3] = "$" + String.format("%,.0f", item.getSubtotal());
            idx++;
        }
        JTable tabla = new JTable(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla.setRowHeight(28);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setBackground(Color.WHITE);
        tabla.setGridColor(new Color(200, 210, 230));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.getTableHeader().setBackground(new Color(44, 62, 140));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(150);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(80);

        // Colores alternos de filas
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 245, 255));
                return c;
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder(10, 14, 0, 14));

        // ===== SECCIÓN TOTAL =====
        JPanel totalSection = new JPanel(new GridBagLayout());
        totalSection.setBackground(new Color(240, 245, 255));
        totalSection.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 4);
        gbc.anchor = GridBagConstraints.WEST;

        // Separador
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(44, 62, 140));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        totalSection.add(sep, gbc);
        gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;

        addFila(totalSection, gbc, 1, "Método de pago:", f.getMetodoPago(), false);
        addFila(totalSection, gbc, 2, "Subtotal:", "$" + String.format("%,.0f", f.getTotal()), false);

        // Total grande
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblTotTit = new JLabel("TOTAL A PAGAR");
        lblTotTit.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotTit.setForeground(new Color(44, 62, 140));
        totalSection.add(lblTotTit, gbc);

        gbc.gridx = 1;
        JLabel lblTotVal = new JLabel("$" + String.format("%,.0f", f.getTotal()));
        lblTotVal.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTotVal.setForeground(new Color(39, 174, 96));
        totalSection.add(lblTotVal, gbc);

        // Observaciones
        if (f.getPedido().getObservaciones() != null && !f.getPedido().getObservaciones().trim().isEmpty()) {
            gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
            JLabel obs = new JLabel("Obs: " + f.getPedido().getObservaciones());
            obs.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            obs.setForeground(Color.GRAY);
            totalSection.add(obs, gbc);
        }

        // ===== PIE + BOTONES =====
        JPanel footer = new JPanel(new BorderLayout(0, 6));
        footer.setBackground(new Color(44, 62, 140));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 20, 12, 20));

        JLabel gracias = new JLabel("¡Gracias por su visita! ", SwingConstants.CENTER);
        gracias.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gracias.setForeground(Color.WHITE);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        btnRow.setOpaque(false);

        JButton btnCerrar  = btnF("Cerrar",   new Color(150, 50, 50));
        JButton btnImprimir = btnF(" Imprimir", new Color(39, 174, 96));

        btnCerrar.addActionListener(e -> dispose());
        btnImprimir.addActionListener(e -> imprimirFactura(f));

        btnRow.add(btnImprimir);
        btnRow.add(btnCerrar);
        footer.add(gracias, BorderLayout.NORTH);
        footer.add(btnRow, BorderLayout.SOUTH);

        // Armado
        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(scrollTabla, BorderLayout.CENTER);
        centro.add(totalSection, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);
        root.add(infoPanel, BorderLayout.AFTER_LAST_LINE);

        JPanel mid = new JPanel(new BorderLayout());
        mid.setOpaque(false);
        mid.add(infoPanel, BorderLayout.NORTH);
        mid.add(centro, BorderLayout.CENTER);

        root.add(mid, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        add(root);
    }

    private void addFila(JPanel p, GridBagConstraints gbc, int row, String clave, String valor, boolean grande) {
        gbc.gridx = 0; gbc.gridy = row;
        JLabel k = new JLabel(clave);
        k.setFont(new Font("Segoe UI", grande ? Font.BOLD : Font.PLAIN, grande ? 16 : 13));
        k.setForeground(new Color(80, 90, 120));
        p.add(k, gbc);
        gbc.gridx = 1;
        JLabel v = new JLabel(valor);
        v.setFont(new Font("Segoe UI", Font.BOLD, grande ? 16 : 13));
        v.setForeground(grande ? new Color(39, 174, 96) : new Color(44, 62, 140));
        p.add(v, gbc);
    }

    private JLabel infoLbl(String t, boolean esEtiqueta) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", esEtiqueta ? Font.BOLD : Font.PLAIN, 13));
        l.setForeground(esEtiqueta ? new Color(60, 80, 140) : new Color(30, 50, 100));
        return l;
    }

    private JButton btnF(String t, Color c) {
        JButton b = new JButton(t);
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(140, 36));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void imprimirFactura(Factura f) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Factura #" + f.getId());
        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;
            Graphics2D g2 = (Graphics2D) graphics;
            g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            double scale = Math.min(
                pageFormat.getImageableWidth()  / getWidth(),
                pageFormat.getImageableHeight() / getHeight());
            g2.scale(scale, scale);
            getContentPane().printAll(g2);
            return Printable.PAGE_EXISTS;
        });
        if (job.printDialog()) {
            try { job.print(); }
            catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Error al imprimir: " + ex.getMessage());
            }
        }
    }
}
