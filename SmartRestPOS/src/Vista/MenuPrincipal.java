package Vista;

import Controlador.Controlador;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class MenuPrincipal extends JFrame {
    private Controlador controlador;

    public MenuPrincipal() {
        controlador = new Controlador();
        setTitle("DEJ-SMART FAST — Sistema de Pedidos, Caja y Facturación");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(560, 480);
        setMinimumSize(new Dimension(480, 420));
        setLocationRelativeTo(null);
        setResizable(true); // Maximizable
        setIconImage(crearIconoApp());
        initUI();
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Inicia maximizado
    }

    /** Genera un ícono de la app dinámicamente (tenedor + cuchillo) */
    private Image crearIconoApp() {
        int size = 64;
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(size, size,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fondo circular azul oscuro
        g.setColor(new Color(30, 40, 100));
        g.fillOval(0, 0, size, size);

        // Letra "D" estilizada
        g.setColor(new Color(100, 200, 255));
        g.setFont(new Font("Segoe UI", Font.BOLD, 38));
        FontMetrics fm = g.getFontMetrics();
        String letra = "D";
        int x = (size - fm.stringWidth(letra)) / 2;
        int y = (size - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(letra, x, y);

        g.dispose();
        return img;
    }

    private void initUI() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(new Color(18, 22, 38));

        // ====== HEADER con Logo ======
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Gradiente del header
                GradientPaint gp = new GradientPaint(0, 0, new Color(22, 40, 110),
                        getWidth(), getHeight(), new Color(10, 18, 60));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setPreferredSize(new Dimension(0, 160));
        header.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Logo + título
        JPanel logoPanel = new JPanel(new GridBagLayout());
        logoPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();

        // Ícono grande
        JLabel iconoLabel = crearIconoLabel();

        // Título principal
        JLabel titulo = new JLabel("DEJ-SMART FAST");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 34));
        titulo.setForeground(new Color(100, 190, 255));

        // Badge BETA
        JLabel betaBadge = new JLabel("BETA") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 160, 0));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(new Color(50, 30, 0));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("BETA", (getWidth() - fm.stringWidth("BETA")) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
            @Override
            public Dimension getPreferredSize() { return new Dimension(42, 20); }
        };
        betaBadge.setOpaque(false);

        // Fila de título + badge
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);
        titleRow.add(titulo);
        titleRow.add(betaBadge);

        // Subtítulo
        JLabel subtitulo = new JLabel("Sistema de Pedidos, Caja y Facturación");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(160, 180, 220));

        // Versión
        JLabel version = new JLabel("VERSION BETA 1.0 — Pasto, Nariño");
        version.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        version.setForeground(new Color(100, 120, 160));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridheight = 3;
        gbc.insets = new Insets(0, 0, 0, 18);
        logoPanel.add(iconoLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.gridheight = 1;
        gbc.insets = new Insets(0, 0, 2, 0);
        gbc.anchor = GridBagConstraints.WEST;
        logoPanel.add(titleRow, gbc);

        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 2, 0);
        logoPanel.add(subtitulo, gbc);

        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 0, 0);
        logoPanel.add(version, gbc);

        header.add(logoPanel, BorderLayout.CENTER);

        // ====== PANEL DE BOTONES ======
        JPanel botonesPanel = new JPanel(new GridLayout(5, 1, 0, 10));
        botonesPanel.setOpaque(false);
        botonesPanel.setBorder(BorderFactory.createEmptyBorder(24, 40, 20, 40));

        JButton btnMesero = crearBoton("Registrar Pedido", new Color(59, 130, 246), new Color(37, 99, 235));
        JButton btnCaja   = crearBoton("Confirmar Pago",     new Color(59, 130, 246), new Color(37, 99, 235));
        JButton btnVentas = crearBoton("Reporte de Ventas Diarias", new Color(245, 158, 11),new Color(217, 119, 6));
        JButton btnConfig = crearBoton("Configuración", new Color(255, 87, 34),new Color(230, 74, 25));
        JButton btnSalir = crearBoton(  "Salir",new Color(255, 59, 48),new Color(220, 38, 38));

        btnMesero.addActionListener(e -> new VistaMesero(controlador).setVisible(true));
        btnCaja.addActionListener(e -> new VistaCaja(controlador).setVisible(true));
        btnVentas.addActionListener(e -> new VistaVentas(controlador).setVisible(true));
        btnConfig.addActionListener(e -> new VistaConfiguracion(controlador).setVisible(true));
        btnSalir.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this, "¿Desea salir de DEJ-SMART FAST?",
                    "Confirmar salida", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) System.exit(0);
        });

        botonesPanel.add(btnMesero);
        botonesPanel.add(btnCaja);
        botonesPanel.add(btnVentas);
        botonesPanel.add(btnConfig);
        botonesPanel.add(btnSalir);

        // ====== FOOTER ======
        JLabel footer = new JLabel("DEJ-SMART FAST  ©2026  —  Todos los derechos reservados",
                SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footer.setForeground(new Color(60, 70, 100));
        footer.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));

        panel.add(header, BorderLayout.NORTH);
        panel.add(botonesPanel, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);

        add(panel);
    }

    private JLabel crearIconoLabel() {
        int size = 72;
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(size, size,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Sombra exterior
        g.setColor(new Color(0, 0, 0, 60));
        g.fillOval(4, 6, size - 4, size - 4);

        // Círculo principal con gradiente
        GradientPaint gp = new GradientPaint(0, 0, new Color(60, 100, 220),
                size, size, new Color(20, 40, 120));
        g.setPaint(gp);
        g.fillOval(0, 0, size - 2, size - 2);

        // Borde interior brillante
        g.setColor(new Color(120, 160, 255, 80));
        g.setStroke(new BasicStroke(2));
        g.drawOval(3, 3, size - 8, size - 8);

        // Letra "D"
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, 42));
        FontMetrics fm = g.getFontMetrics();
        String s = "D";
        g.drawString(s, (size - fm.stringWidth(s)) / 2 - 1, (size + fm.getAscent() - fm.getDescent()) / 2 - 2);

        g.dispose();
        return new JLabel(new ImageIcon(img));
    }

    private JButton crearBoton(String texto, Color colorBase, Color colorHover) {
        JButton btn = new JButton(texto) {
            private boolean hover = false;
            {
                addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseEntered(java.awt.event.MouseEvent e) { hover = true; repaint(); }
                    public void mouseExited(java.awt.event.MouseEvent e) { hover = false; repaint(); }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = hover ? colorHover : colorBase;
                GradientPaint gp = new GradientPaint(0, 0, c.brighter(),
                        0, getHeight(), c.darker());
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Brillo superior
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 12, 12);

                // Texto
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                        (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 48));
        return btn;
    }
}
