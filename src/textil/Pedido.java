package textil;

import java.time.LocalDate;
import java.util.ArrayList;

public class Pedido {

    // Etapas en orden. "Cancelado" se puede elegir en cualquier momento.
    public static final String[] ETAPAS = {
        "Registrado", "Confirmado", "En Corte", "En Confección", "En Acabado", "Listo para Despacho", "Entregado"
    };
    public static final String CANCELADO = "Cancelado";

    private int numero;
    private Cliente cliente;
    private LocalDate fecha, entrega;
    private ArrayList<DetallePedido> detalles = new ArrayList<DetallePedido>();
    private String estado = "Registrado";
    private double adelanto;
    private boolean logo;
    private ArrayList<String> historial = new ArrayList<String>();

    public Pedido(int n, Cliente c, LocalDate e, boolean logo) {
        numero = n;
        cliente = c;
        fecha = LocalDate.now();
        entrega = e;
        this.logo = logo;
        historial.add("Registrado: " + fecha);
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

    public ArrayList<DetallePedido> getDetalles() {
        return detalles;
    }

    public int cantidad() {
        int n = 0;
        for (DetallePedido d : detalles) n += d.getCantidad();
        return n;
    }

    public double subtotal() {
        double x = 0;
        for (DetallePedido d : detalles) x += d.subtotal();
        return x;
    }

    public double descuento() {
        return subtotal() * cliente.calcularDescuento(cantidad(), logo);
    }

    public double total() {
        return subtotal() - descuento();
    }

    public double getAdelanto() {
        return adelanto;
    }

    public void setAdelanto(double a) {
        adelanto = a;
    }

    /** Devuelve la etapa que sigue, o null si el pedido ya terminó (Entregado o Cancelado). */
    public String siguienteEtapa() {
        for (int i = 0; i < ETAPAS.length - 1; i++) {
            if (ETAPAS[i].equals(estado)) return ETAPAS[i + 1];
        }
        return null;
    }

    /** Revisa que el cambio de estado sea válido, sin cambiar nada. */
    public void validarCambio(String nuevo) {
        String siguiente = siguienteEtapa();
        if (siguiente == null) throw new IllegalStateException("El pedido ya está cerrado");
        if (!nuevo.equals(siguiente) && !nuevo.equals(CANCELADO))
            throw new IllegalStateException("Solo se puede avanzar a \"" + siguiente + "\" o cancelar el pedido");
    }

    public void cambiarEstado(String nuevo) {
        validarCambio(nuevo);
        estado = nuevo;
        historial.add(nuevo + ": " + LocalDate.now());
    }

    public String historial() {
        return String.join(" -> ", historial);
    }

    @Override
    public String toString() {
        return "#" + numero + " | " + cliente.getNombre() + " | " + cantidad() + " prendas | " + estado + " | Entrega: " + entrega;
    }
}
