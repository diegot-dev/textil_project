package textil;

public class Institucional extends Cliente {
    public Institucional(String d, String n, String t, String c, String dir) {
        super(d, n, t, c, dir, "Institucional");
    }
    public double calcularDescuento(int q, boolean logo) {
        return logo?0.08:0.03;
    }
}
