package textil;

public class Casaca extends Prenda {

    private double costoForro, costoAvios;

    public Casaca(String c, String n, String t, double s, double m, double l, double xl, int min, double pv, double ct, double cc, double forro, double avios, String e) {
        super(c, n, "Casaca", t, s, m, l, xl, min, pv, ct, cc, e);
        costoForro=forro;
        costoAvios=avios;
    }

    @Override public double calcularCostoProduccion(String talla) {
        return consumo(talla)*costoTela+costoCostura+costoForro+costoAvios;
    }

}
