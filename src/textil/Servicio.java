package textil;

public class Servicio {
    String nombre;
    double precio;
    public Servicio(String n, double p) {
        nombre=n;
        precio=p;
    }
    public String getNombre() {
        return nombre;
    }
    public double getPrecio() {
        return precio;
    }
    public String toString() {
        return nombre+" | S/"+precio+" por prenda";
    }
}
