package textil;

public class DetallePedido {
    Prenda prenda;
    String talla, color;
    int cantidad;
    public DetallePedido(Prenda p, String t, String c, int q) {
        prenda=p;
        talla=t;
        color=c;
        cantidad=q;
    }
    public double subtotal() {
        return prenda.getPrecioVenta()*cantidad;
    }
    public double metros() {
        return prenda.consumo(talla)*cantidad*1.05;
    }
    public String toString() {
        return prenda.getNombre()+" | "+talla+" | "+color+" | "+cantidad;
    }
}
