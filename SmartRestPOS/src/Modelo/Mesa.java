package Modelo;

public class Mesa {
    private int numero;
    private boolean ocupada;

    public Mesa(int numero) {
        this.numero = numero;
        this.ocupada = false;
    }

    public int getNumero() { return numero; }
    public boolean isOcupada() { return ocupada; }
    public void setOcupada(boolean ocupada) { this.ocupada = ocupada; }

    @Override
    public String toString() { return "Mesa " + numero + (ocupada ? " [Ocupada]" : " [Libre]"); }
}
