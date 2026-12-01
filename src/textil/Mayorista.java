package textil;

public class Mayorista extends Cliente {
    public Mayorista(String d, String n, String t, String c, String dir) {
        super(d, n, t, c, dir, "Mayorista");
    }
    public double calcularDescuento(int q, boolean logo) {
        return q>=200?0.10:0;
    }
}
