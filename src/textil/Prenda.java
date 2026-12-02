package textil;

public abstract class Prenda {
    public static final String ACTIVO = "Activo";
    public static final String DESCONTINUADO = "Descontinuado";

    protected String codigo, nombre, tipo, tela, estado;

    protected double consumoS, consumoM, consumoL, consumoXL, precioVenta, costoTela, costoCostura;

    protected int minutos;

    public Prenda(String codigo, String nombre, String tipo, String tela, double s, double m, double l, double xl, int minutos, double precioVenta, double costoTela, double costoCostura, String estado) {

        this.codigo=codigo;
        this.nombre=nombre;
        this.tipo=tipo;
        this.tela=tela;
        this.consumoS=s;
        this.consumoM=m;
        this.consumoL=l;
        this.consumoXL=xl;
        this.minutos=minutos;
        this.precioVenta=precioVenta;
        this.costoTela=costoTela;
        this.costoCostura=costoCostura;
        this.estado=estado;

    }

    public abstract double calcularCostoProduccion(String talla);

    public double consumo(String talla) {
        switch(talla.toUpperCase()) {
            case "S":return consumoS;
            case "M":return consumoM;
            case "L":return consumoL;
            case "XL":return consumoXL;
            default:throw new IllegalArgumentException("Talla no válida: "+talla);
        }
    }

    public String getCodigo() {
        return codigo;
    }
    public String getNombre() {
        return nombre;
    }
    public String getTipo() {
        return tipo;
    }
    public String getTela() {
        return tela;
    }
    public String getEstado() {
        return estado;
    }
    public double getPrecioVenta() {
        return precioVenta;
    }

    public void setEstado(String e) {
        estado=e;
    }

    @Override public String toString() {
        return codigo+" | "+nombre+" | "+tipo+" | "+tela+" | S/"+String.format("%.2f", precioVenta)+" | "+estado;
    }

}
