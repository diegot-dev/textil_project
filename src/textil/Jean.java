package textil;

public class Jean extends Prenda {

    private double costoLavado;

    public Jean(String c, String n, String t, double s, double m, double l, double xl, int min, double pv, double ct, double cc, double lavado, String e) {
        super(c, n, "Jean", t, s, m, l, xl, min, pv, ct, cc, e);
        costoLavado=lavado;
    }

    @Override public double calcularCostoProduccion(String talla) {
        return consumo(talla)*costoTela+costoCostura+costoLavado;
    }

}
