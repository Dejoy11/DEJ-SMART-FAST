package Modelo;

import java.util.ArrayList;
import java.util.List;

public class Pedido {
    private int id;
    private Mesero mesero;
    private Mesa mesa;
    private List<ItemPedido> items;
    private String estado; // "ABIERTO", "PAGADO"
    private String observaciones;
    private String tipoServicio; // "SERVIR_EN_MESA", "PARA_LLEVAR"
    private double cargoDesechable; // Cargo extra por empaque

    public static final double CARGO_DESECHABLE = 1000.0;

    public Pedido(int id, Mesero mesero, Mesa mesa) {
        this.id = id;
        this.mesero = mesero;
        this.mesa = mesa;
        this.items = new ArrayList<>();
        this.estado = "ABIERTO";
        this.observaciones = "";
        this.tipoServicio = "SERVIR_EN_MESA";
        this.cargoDesechable = 0.0;
    }

    public void agregarItem(Producto producto, int cantidad) {
        for (ItemPedido item : items) {
            if (item.getProducto().getId() == producto.getId()) {
                item.setCantidad(item.getCantidad() + cantidad);
                return;
            }
        }
        items.add(new ItemPedido(producto, cantidad));
    }

    public void eliminarItem(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
        }
    }

    public double calcularSubtotalProductos() {
        double total = 0;
        for (ItemPedido item : items) total += item.getSubtotal();
        return total;
    }

    public double calcularTotal() {
        return calcularSubtotalProductos() + cargoDesechable;
    }

    public void setTipoServicio(String tipo) {
        this.tipoServicio = tipo;
        if ("PARA_LLEVAR".equals(tipo)) {
            this.cargoDesechable = CARGO_DESECHABLE;
        } else {
            this.cargoDesechable = 0.0;
        }
    }

    public int getId() { return id; }
    public Mesero getMesero() { return mesero; }
    public Mesa getMesa() { return mesa; }
    public List<ItemPedido> getItems() { return items; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String obs) { this.observaciones = obs; }
    public String getTipoServicio() { return tipoServicio; }
    public double getCargoDesechable() { return cargoDesechable; }

    @Override
    public String toString() {
        String tipo = "PARA_LLEVAR".equals(tipoServicio) ? "" : "";
        return "Pedido #" + id + tipo + " | " + mesa + " | " + mesero.getNombre() +
               " | $" + String.format("%.2f", calcularTotal());
    }
}
