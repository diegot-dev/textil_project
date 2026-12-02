package textil;

public class Insumo {

    private String codigo, nombre;
    private int stock, stockMinimo;
    private double costo;

    public Insumo(String c, String n, int s, int min, double costo) {
        codigo = c;
        nombre = n;
        stock = s;
        stockMinimo = min;
        this.costo = costo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getStock() {
        return stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public double getCosto() {
        return costo;
    }

    public boolean necesitaReposicion() {
        return stock < stockMinimo;
    }

    public void descontar(int q) {
        if (q > stock) throw new IllegalArgumentException("Stock insuficiente de " + nombre);
        stock -= q;
    }

    @Override
    public String toString() {
        return codigo + " | " + nombre + " | Stock: " + stock + " | Mínimo: " + stockMinimo + (necesitaReposicion() ? "  [REPOSICIÓN]" : "");
    }
}
