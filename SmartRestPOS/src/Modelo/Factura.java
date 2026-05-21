package Modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Factura {
    private int id;
    private Pedido pedido;
    private double total;
    private String metodoPago;
    private LocalDateTime fechaHora;

    public Factura(int id, Pedido pedido, String metodoPago) {
        this.id = id;
        this.pedido = pedido;
        this.total = pedido.calcularTotal();
        this.metodoPago = metodoPago;
        this.fechaHora = LocalDateTime.now();
    }

    public int getId() { return id; }
    public Pedido getPedido() { return pedido; }
    public double getTotal() { return total; }
    public String getMetodoPago() { return metodoPago; }
    public LocalDateTime getFechaHora() { return fechaHora; }

    public String generarTextoFactura() {
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        sb.append("==============================\n");
        sb.append("       DEJSMART FAST\n");
        sb.append("==============================\n");
        sb.append("Factura #: ").append(id).append("\n");
        sb.append("Fecha: ").append(fechaHora.format(fmt)).append("\n");
        sb.append("Mesa: ").append(pedido.getMesa().getNumero()).append("\n");
        sb.append("Mesero: ").append(pedido.getMesero().getNombre()).append("\n");
        sb.append("Tipo: ").append("PARA_LLEVAR".equals(pedido.getTipoServicio()) ? "Para Llevar" : "Servir en Mesa").append("\n");
        sb.append("------------------------------\n");
        for (ItemPedido item : pedido.getItems()) {
            sb.append(item.getProducto().getNombre())
              .append(" x").append(item.getCantidad())
              .append("  $").append(String.format("%.2f", item.getSubtotal())).append("\n");
        }
        if (pedido.getCargoDesechable() > 0) {
            sb.append("Cargo desechable/empaque: $").append(String.format("%.2f", pedido.getCargoDesechable())).append("\n");
        }
        sb.append("------------------------------\n");
        sb.append("TOTAL: $").append(String.format("%.2f", total)).append("\n");
        sb.append("Pago: ").append(metodoPago).append("\n");
        sb.append("==============================\n");
        sb.append("       ¡Gracias!\n");
        return sb.toString();
    }
}
