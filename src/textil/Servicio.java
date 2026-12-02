package textil;

public class Servicio {

    private String nombre;
    private double precio;

    public Servicio(String n, double p) {
        nombre = n;
        precio = p;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    @Override
    public String toString() {
        return nombre + " | S/" + precio + " por prenda";
    }
}
