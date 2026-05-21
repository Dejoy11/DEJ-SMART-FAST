package Modelo;

public class Producto {
    private int id;
    private String nombre;
    private double precio;
    private String urlImagen;
    private String categoria; // "COMIDA", "BEBIDA", "OTRO"

    public Producto(int id, String nombre, double precio, String urlImagen, String categoria) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.urlImagen = urlImagen;
        this.categoria = categoria;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public String getUrlImagen() { return urlImagen; }
    public String getCategoria() { return categoria; }
    public void setPrecio(double precio) { this.precio = precio; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setUrlImagen(String urlImagen) { this.urlImagen = urlImagen; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    @Override
    public String toString() { return nombre + " - $" + String.format(",.0f", precio); }
}
