package textil;

public class DetallePedido {

    private static final double MERMA = 1.05; // 5% extra de tela por desperdicio

    private Prenda prenda;
    private String talla, color;
    private int cantidad;

    public DetallePedido(Prenda p, String t, String c, int q) {
        if (q < 1) throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        p.consumo(t); // si la talla no existe, lanza un error
        prenda = p;
        talla = t;
        color = c;
        cantidad = q;
    }

    public Prenda getPrenda() {
        return prenda;
    }

    public String getTalla() {
        return talla;
    }

    public String getColor() {
        return color;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double subtotal() {
        return prenda.getPrecioVenta() * cantidad;
    }

    public double metros() {
        return prenda.consumo(talla) * cantidad * MERMA;
    }

    @Override
    public String toString() {
        return prenda.getNombre() + " | " + talla + " | " + color + " | " + cantidad;
    }
}
