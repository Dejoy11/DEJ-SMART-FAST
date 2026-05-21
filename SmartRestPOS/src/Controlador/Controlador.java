package Controlador;

import Modelo.*;
import java.util.ArrayList;
import java.util.List;

public class Controlador {
    private List<Mesero> meseros;
    private List<Mesa> mesas;
    private List<Producto> productos;
    private List<Pedido> pedidos;
    private List<Factura> facturas;
    private List<Double> ventasDiarias;
    private List<String> mediosPago;

    // Credenciales administrador
    private String usuarioAdmin = "Esteban";
    private String contrasenaAdmin = "Invict";

    private int contadorPedidos = 1;
    private int contadorFacturas = 1;
    private int contadorProductos = 11;
    private int contadorMeseros = 6;

    public Controlador() {
        meseros = new ArrayList<>();
        mesas = new ArrayList<>();
        productos = new ArrayList<>();
        pedidos = new ArrayList<>();
        facturas = new ArrayList<>();
        ventasDiarias = new ArrayList<>();
        mediosPago = new ArrayList<>();
        cargarDatosEjemplo();
    }

    private void cargarDatosEjemplo() {
        meseros.add(new Mesero(1, "Profe Ernesto"));
        meseros.add(new Mesero(2, "Esteban Dejoy"));
        meseros.add(new Mesero(3, "Juan Rodriguez"));
        meseros.add(new Mesero(4, "Sara Andrade"));
        meseros.add(new Mesero(5, "Valentina Izquierdo"));

        for (int i = 1; i <= 8; i++) mesas.add(new Mesa(i));

        // Comidas
        productos.add(new Producto(1,  "Hamburguesa",    25000, "https://images.vexels.com/media/users/3/271221/isolated/preview/7f2a6afda16a3d7a5e04764fe57099cd-icono-detallado-de-hamburguesa.png", "COMIDA"));
        productos.add(new Producto(2,  "Perro Ranchero",       18000, "https://images.vexels.com/media/users/3/271224/isolated/preview/e9737fb6b25b8052a80e81fdc9f5f513-icono-detallado-de-perrito-caliente.png", "COMIDA"));
        productos.add(new Producto(3,  "Salchi Gratinada",         22000, "https://img.magnific.com/vector-gratis/ilustracion-salchipapa-dibujada-mano_52683-53445.jpg?semt=ais_hybrid&w=740&q=80", "COMIDA"));
        productos.add(new Producto(4,  "Toston de res",18000, "https://cdn-icons-png.magnific.com/512/6040/6040439.png", "COMIDA"));
        productos.add(new Producto(5,  "Crispetas de pollo",  17500, "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTZ5Cu2AQFlHJ3AeBRq3CM4WcFJ0ym6qIfttQ&s", "COMIDA"));
        productos.add(new Producto(6,  "Sandwich Cubano",        1500, "https://cdn-icons-png.flaticon.com/512/2821/2821805.png", "COMIDA"));
        productos.add(new Producto(7,  "Pollo broaster",        1700, "https://cdn-icons-png.magnific.com/512/5787/5787040.png", "COMIDA"));
        productos.add(new Producto(8,  "Pizza Hawaiana",        7500, "https://www.shutterstock.com/image-vector/tasty-slice-hawaiian-pizza-melting-260nw-2656029269.jpg", "COMIDA"));
        productos.add(new Producto(9,  "Pizza 4 quesos",        7500, "https://thumbs.dreamstime.com/z/sabrosa-pizza-cuatro-quesos-deliciosa-con-vista-superior-de-aislados-fondo-blanco-icono-comida-r%C3%A1pida-tradicional-plana-en-italia-172074934.jpg", "COMIDA"));
        productos.add(new Producto(10,  "Tiramisu",        5000, "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTOeDaDcXQO7-HbI501_3JNv-UCgzeo7sy6Lw&s", "COMIDA"));
        productos.add(new Producto(11,  "Tarta de queso",        6000, "https://cdn-icons-png.flaticon.com/512/3956/3956147.png", "COMIDA"));
        // Bebidas
        productos.add(new Producto(12,  "Jugo Natural 500ml",    5000, "https://cdn-icons-png.flaticon.com/512/4967/4967334.png", "BEBIDA"));
        productos.add(new Producto(13,  "Coca-Cola 450ml",         5000, "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT_Ngcf67QHgPJmFZzuBtJYwKeBzwoxUUw8fg&s", "BEBIDA"));
        productos.add(new Producto(14,  "Postobon 450ml",         4000, "https://cdn-icons-png.flaticon.com/512/1237/1237004.png", "BEBIDA"));
        productos.add(new Producto(15,  "Poker",         3500, "https://images.seeklogo.com/logo-png/18/1/cerveza-poker-logo-png_seeklogo-184736.png", "BEBIDA"));
        productos.add(new Producto(16,  "Corona",            5000, "https://www.shutterstock.com/image-vector/corona-extra-icon-logo-symbol-600nw-2317183167.jpg", "BEBIDA"));
        productos.add(new Producto(17, "Café",            3000, "https://images.vexels.com/media/users/3/329789/isolated/preview/6bc064d7363bfcd8fd246bf49e5fd1d9-icono-de-arte-de-espuma-de-cafe.png", "BEBIDA"));
        productos.add(new Producto(18, "Botella de agua",            2000, "https://cdn-icons-png.flaticon.com/512/1079/1079131.png", "BEBIDA"));
        productos.add(new Producto(19, "B/Aguardiente",            50000, "https://cdn-icons-png.flaticon.com/512/3187/3187734.png", "BEBIDA"));
        productos.add(new Producto(20, "B/Tequila",            48000, "https://cdn-icons-png.flaticon.com/512/3498/3498217.png", "BEBIDA"));

        // Medios de pago
        mediosPago.add("Efectivo");
        mediosPago.add("Tarjeta Débito");
        mediosPago.add("Tarjeta Crédito");
        mediosPago.add("Transferencia");
        mediosPago.add("Nequi");
        mediosPago.add("Daviplata");
    }

    // --- AUTENTICACIÓN ADMIN ---
    public boolean autenticarAdmin(String usuario, String contrasena) {
        return usuarioAdmin.equals(usuario) && contrasenaAdmin.equals(contrasena);
    }
    public void setCredencialesAdmin(String usuario, String contrasena) {
        this.usuarioAdmin = usuario;
        this.contrasenaAdmin = contrasena;
    }
    public String getUsuarioAdmin() { return usuarioAdmin; }

    // --- MESEROS CRUD ---
    public void agregarMesero(String nombre) {
        meseros.add(new Mesero(contadorMeseros++, nombre));
    }
    public void eliminarMesero(Mesero m) { meseros.remove(m); }

    // --- PRODUCTOS CRUD ---
    public void agregarProducto(String nombre, double precio, String categoria, String urlImagen) {
        productos.add(new Producto(contadorProductos++, nombre, precio, urlImagen, categoria));
    }
    public void eliminarProducto(Producto p) { productos.remove(p); }
    public void actualizarPrecioProducto(Producto p, double nuevoPrecio) { p.setPrecio(nuevoPrecio); }
    public void actualizarImagenProducto(Producto p, String url) { p.setUrlImagen(url); }

    // --- MEDIOS DE PAGO CRUD ---
    public void agregarMedioPago(String medio) {
        if (!mediosPago.contains(medio)) mediosPago.add(medio);
    }
    public void eliminarMedioPago(String medio) { mediosPago.remove(medio); }
    public List<String> getMediosPago() { return mediosPago; }

    // --- MESAS ---
    public void agregarMesa() { mesas.add(new Mesa(mesas.size() + 1)); }
    public void eliminarUltimaMesa() { if (!mesas.isEmpty()) mesas.remove(mesas.size() - 1); }

    // --- PEDIDOS ---
    public Pedido crearPedido(Mesero mesero, Mesa mesa) {
        Pedido p = new Pedido(contadorPedidos++, mesero, mesa);
        pedidos.add(p);
        mesa.setOcupada(true);
        return p;
    }

    public void agregarProductoAPedido(Pedido pedido, Producto producto, int cantidad) {
        pedido.agregarItem(producto, cantidad);
    }

    public void eliminarItemDePedido(Pedido pedido, int index) {
        pedido.eliminarItem(index);
    }

    public List<Pedido> getPedidosAbiertos() {
        List<Pedido> abiertos = new ArrayList<>();
        for (Pedido p : pedidos)
            if (p.getEstado().equals("ABIERTO")) abiertos.add(p);
        return abiertos;
    }

    // --- CAJA / FACTURACIÓN ---
    public Factura confirmarPago(Pedido pedido, String metodoPago) {
        Factura f = new Factura(contadorFacturas++, pedido, metodoPago);
        facturas.add(f);
        pedido.setEstado("PAGADO");
        pedido.getMesa().setOcupada(false);
        ventasDiarias.add(f.getTotal());
        return f;
    }

    // --- VENTAS ---
    public double getTotalVentasDiarias() {
        double total = 0;
        for (double v : ventasDiarias) total += v;
        return total;
    }

    public int getCantidadVentas() { return ventasDiarias.size(); }
    public List<Factura> getFacturas() { return facturas; }

    // Estadísticas por producto
    public int getCantidadVendidaProducto(String nombreProducto) {
        int total = 0;
        for (Factura f : facturas) {
            for (ItemPedido item : f.getPedido().getItems()) {
                if (item.getProducto().getNombre().toLowerCase()
                        .contains(nombreProducto.toLowerCase())) {
                    total += item.getCantidad();
                }
            }
        }
        return total;
    }

    public double getIngresoProducto(String nombreProducto) {
        double total = 0;
        for (Factura f : facturas) {
            for (ItemPedido item : f.getPedido().getItems()) {
                if (item.getProducto().getNombre().toLowerCase()
                        .contains(nombreProducto.toLowerCase())) {
                    total += item.getSubtotal();
                }
            }
        }
        return total;
    }

    // --- GETTERS ---
    public List<Mesero> getMeseros() { return meseros; }
    public List<Mesa> getMesas() { return mesas; }
    public List<Producto> getProductos() { return productos; }
    public List<Pedido> getPedidos() { return pedidos; }

    public List<Producto> getProductosPorCategoria(String categoria) {
        List<Producto> lista = new ArrayList<>();
        for (Producto p : productos)
            if (p.getCategoria().equals(categoria)) lista.add(p);
        return lista;
    }
}
