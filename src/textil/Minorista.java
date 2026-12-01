package textil;

public class Minorista extends Cliente {
    public Minorista(String d, String n, String t, String c, String dir) {
        super(d, n, t, c, dir, "Minorista");
    }
    public double calcularDescuento(int q, boolean logo) {
        return 0;
    }
}
