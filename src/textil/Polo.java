package textil;

public class Polo extends Prenda {

    public Polo(String c, String n, String t, double s, double m, double l, double xl, int min, double pv, double ct, double cc, String e) {
        super(c, n, "Polo", t, s, m, l, xl, min, pv, ct, cc, e);
    }

    @Override public double calcularCostoProduccion(String talla) {
        return consumo(talla)*costoTela+costoCostura;
    }

}
