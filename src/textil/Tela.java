package textil;

public class Tela {

    private String codigo, tipo, color;
    private double stock, costoMetro;

    public Tela(String c, String t, String color, double s, double costo) {
        codigo = c;
        tipo = t;
        this.color = color;
        stock = s;
        costoMetro = costo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTipo() {
        return tipo;
    }

    public String getColor() {
        return color;
    }

    public double getStock() {
        return stock;
    }

    public double getCostoMetro() {
        return costoMetro;
    }

    public void descontar(double m) {
        if (m > stock) throw new IllegalArgumentException("Stock insuficiente de tela");
        stock -= m;
    }

    public void reponer(double m) {
        stock += m;
    }

    @Override
    public String toString() {
        return codigo + " | " + tipo + " | " + color + " | " + String.format("%.2f", stock) + " m | S/" + costoMetro + "/m";
    }
}
