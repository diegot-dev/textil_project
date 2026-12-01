package textil;

import java.time.LocalDate;
import java.util.ArrayList;

public class Pedido {
    int numero;
    Cliente cliente;
    LocalDate fecha, entrega;
    ArrayList<DetallePedido> detalles=new ArrayList<DetallePedido>();
    String estado="Registrado";
    double adelanto;
    boolean logo;
    ArrayList<String> historial=new ArrayList<String>();

    public Pedido(int n, Cliente c, LocalDate e, boolean logo) {
        numero=n;
        cliente=c;
        fecha=LocalDate.now();
        entrega=e;
        this.logo=logo;
        historial.add("Registrado: "+fecha);
    }

    public void agregar(DetallePedido d) {
        detalles.add(d);
    }
    public int getNumero() {
        return numero;
    }
    public String getEstado() {
        return estado;
    }
    public Cliente getCliente() {
        return cliente;
    }
    public LocalDate getEntrega() {
        return entrega;
    }
    public int cantidad() {
        int n=0;
        for(DetallePedido d:detalles)n+=d.cantidad;
        return n;
    }
    public double subtotal() {
        double x=0;
        for(DetallePedido d:detalles)x+=d.subtotal();
        return x;
    }
    public double descuento() {
        return subtotal()*cliente.calcularDescuento(cantidad(), logo);
    }
    public double total() {
        return subtotal()-descuento();
    }
    public double getAdelanto() {
        return adelanto;
    }
    public void setAdelanto(double a) {
        adelanto=a;
    }
    public void cambiarEstado(String e) {
        if(estado.equals("Entregado")||estado.equals("Cancelado"))throw new IllegalStateException("El pedido ya está cerrado");
        estado=e;
        historial.add(e+": "+LocalDate.now());
    }
    public String historial() {
        return String.join(" -> ", historial);
    }
    public String toString() {
        return "#"+numero+" | "+cliente.getNombre()+" | "+cantidad()+" prendas | "+estado+" | Entrega: "+entrega;
    }
}
