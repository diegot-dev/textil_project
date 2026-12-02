package textil;

import java.time.LocalDate;

/** Almacén temporal en memoria mediante arreglos de objetos, como exige el proyecto. */
public class SistemaTextil {

    private static final int MIN_PRENDAS = 50;       // mínimo de prendas por pedido
    private static final int DIAS_MIN_ENTREGA = 7;   // la entrega debe ser dentro de 7 días o más
    private static final double ADELANTO = 0.5;      // 50% de adelanto al confirmar
    private static final double STOCK_MIN_TELA = 100; // metros

    public Empleado[] empleados = new Empleado[100];
    public Prenda[] prendas = new Prenda[200];
    public Cliente[] clientes = new Cliente[200];
    public Tela[] telas = new Tela[200];
    public Insumo[] insumos = new Insumo[200];
    public Servicio[] servicios = new Servicio[100];
    public Pedido[] pedidos = new Pedido[300];
    public int nEmpleados, nPrendas, nClientes, nTelas, nInsumos, nServicios, nPedidos;
    private int correlativoPedido = 1;

    public SistemaTextil() {
        cargarDatosDemo();
    }

    private void cargarDatosDemo() {
        empleados[nEmpleados++] = new Empleado("00000001", "Administrador", "General", "admin", "admin123", Empleado.ROL_ADMIN);
        empleados[nEmpleados++] = new Empleado("00000002", "Ejecutivo", "Ventas", "ventas", "1234", Empleado.ROL_VENTAS);
        empleados[nEmpleados++] = new Empleado("00000003", "Jefe", "Produccion", "produccion", "1234", Empleado.ROL_PRODUCCION);
        telas[nTelas++] = new Tela("T001", "Jersey Algodón Pima", "Negro", 800, 18.5);
        telas[nTelas++] = new Tela("T002", "Denim", "Azul", 500, 24);
        telas[nTelas++] = new Tela("T003", "Taslan", "Azul marino", 350, 16);
        insumos[nInsumos++] = new Insumo("I001", "Hilo", 5000, 500, 0.08);
        insumos[nInsumos++] = new Insumo("I002", "Cierres", 600, 100, 1.8);
        insumos[nInsumos++] = new Insumo("I003", "Botones", 2000, 300, 0.25);
        servicios[nServicios++] = new Servicio("Estampado", 3.5);
        servicios[nServicios++] = new Servicio("Bordado de logo", 5.0);
        servicios[nServicios++] = new Servicio("Empaque personalizado", 1.2);
        prendas[nPrendas++] = new Polo("P001", "Polo básico", "Jersey Algodón Pima", 0.65, 0.70, 0.78, 0.85, 18, 25, 18.5, 5, Prenda.ACTIVO);
        prendas[nPrendas++] = new Jean("J001", "Jean clásico", "Denim", 1.25, 1.35, 1.45, 1.55, 45, 65, 24, 14, 4, Prenda.ACTIVO);
        prendas[nPrendas++] = new Casaca("C001", "Casaca urbana", "Taslan", 1.5, 1.6, 1.75, 1.9, 55, 95, 16, 22, 8, 6, Prenda.ACTIVO);
        clientes[nClientes++] = new Minorista("11111111", "Cliente Minorista", "999111111", "cliente@mail.com", "Lima");
        clientes[nClientes++] = new Mayorista("22222222", "Tienda Gamarra", "999222222", "tienda@mail.com", "La Victoria");
    }

    /** Evita salirse del arreglo cuando ya no hay espacio. */
    private void validarEspacio(int usados, int capacidad, String nombre) {
        if (usados >= capacidad) throw new IllegalStateException("No hay espacio para más " + nombre);
    }

    public Empleado login(String u, String p) {
        for (int i = 0; i < nEmpleados; i++) {
            if (empleados[i].getUsuario().equals(u) && empleados[i].claveCorrecta(p)) return empleados[i];
        }
        return null;
    }

    public void agregarEmpleado(Empleado e) {
        validarEspacio(nEmpleados, empleados.length, "empleados");
        for (int i = 0; i < nEmpleados; i++) {
            if (empleados[i].getDni().equals(e.getDni()) || empleados[i].getUsuario().equals(e.getUsuario()))
                throw new IllegalArgumentException("DNI o usuario ya registrado");
        }
        empleados[nEmpleados++] = e;
    }

    public void agregarPrenda(Prenda p) {
        validarEspacio(nPrendas, prendas.length, "prendas");
        for (int i = 0; i < nPrendas; i++) {
            if (prendas[i].getCodigo().equals(p.getCodigo())) throw new IllegalArgumentException("Código de prenda duplicado");
        }
        prendas[nPrendas++] = p;
    }

    public void agregarCliente(Cliente c) {
        validarEspacio(nClientes, clientes.length, "clientes");
        for (int i = 0; i < nClientes; i++) {
            if (clientes[i].getDocumento().equals(c.getDocumento())) throw new IllegalArgumentException("Documento ya registrado");
        }
        clientes[nClientes++] = c;
    }

    public void agregarTela(Tela t) {
        validarEspacio(nTelas, telas.length, "telas");
        for (int i = 0; i < nTelas; i++) {
            if (telas[i].getCodigo().equals(t.getCodigo())) throw new IllegalArgumentException("Código duplicado");
        }
        telas[nTelas++] = t;
    }

    public void agregarInsumo(Insumo x) {
        validarEspacio(nInsumos, insumos.length, "insumos");
        for (int i = 0; i < nInsumos; i++) {
            if (insumos[i].getCodigo().equals(x.getCodigo())) throw new IllegalArgumentException("Código duplicado");
        }
        insumos[nInsumos++] = x;
    }

    /** Primero valida todo; el pedido solo se crea (y gasta un número) si todo está bien. */
    public Pedido registrarPedido(Cliente c, LocalDate entrega, DetallePedido[] detalles, boolean logo) {
        validarEspacio(nPedidos, pedidos.length, "pedidos");
        if (detalles == null || detalles.length < 1) throw new IllegalArgumentException("Agregue detalles al pedido");
        int total = 0;
        for (DetallePedido d : detalles) {
            Prenda prenda = d.getPrenda();
            if (!prenda.getEstado().equals(Prenda.ACTIVO))
                throw new IllegalArgumentException("La prenda " + prenda.getNombre() + " está descontinuada");
            Tela tela = buscarTela(prenda.getTela());
            double requerido = d.metros();
            if (tela == null || tela.getStock() < requerido)
                throw new IllegalArgumentException("Tela insuficiente: " + prenda.getTela() + ". Requiere " + String.format("%.2f", requerido) + " m");
            total += d.getCantidad();
        }
        if (total < MIN_PRENDAS) throw new IllegalArgumentException("El pedido debe tener mínimo " + MIN_PRENDAS + " prendas");
        if (entrega.isBefore(LocalDate.now().plusDays(DIAS_MIN_ENTREGA)))
            throw new IllegalArgumentException("La entrega debe ser dentro de al menos " + DIAS_MIN_ENTREGA + " días");

        Pedido p = new Pedido(correlativoPedido++, c, entrega, logo);
        for (DetallePedido d : detalles) p.agregar(d);
        pedidos[nPedidos++] = p;
        return p;
    }

    public Tela buscarTela(String nombre) {
        for (int i = 0; i < nTelas; i++) {
            if (telas[i].getTipo().equalsIgnoreCase(nombre)) return telas[i];
        }
        return null;
    }

    public void cambiarEstado(Pedido p, String estado) {
        p.validarCambio(estado); // si no es válido, falla antes de tocar el stock
        if (estado.equals("Confirmado")) {
            p.setAdelanto(p.total() * ADELANTO);
        }
        if (estado.equals("En Corte")) {
            descontarTelas(p);
        }
        p.cambiarEstado(estado);
    }

    /** Revisa que alcance la tela para todo el pedido y recién entonces la descuenta. */
    private void descontarTelas(Pedido p) {
        for (DetallePedido d : p.getDetalles()) {
            Tela t = buscarTela(d.getPrenda().getTela());
            if (t == null || t.getStock() < d.metros())
                throw new IllegalArgumentException("Tela insuficiente para " + d.getPrenda().getNombre());
        }
        for (DetallePedido d : p.getDetalles()) {
            buscarTela(d.getPrenda().getTela()).descontar(d.metros());
        }
    }

    public String reporteStock() {
        String s = "TELAS POR DEBAJO DE " + (int) STOCK_MIN_TELA + " METROS:\n";
        boolean hay = false;
        for (int i = 0; i < nTelas; i++) {
            if (telas[i].getStock() < STOCK_MIN_TELA) {
                s += telas[i] + "\n";
                hay = true;
            }
        }
        if (!hay) s += "(ninguna)\n";

        s += "\nINSUMOS POR DEBAJO DEL MÍNIMO:\n";
        hay = false;
        for (int i = 0; i < nInsumos; i++) {
            if (insumos[i].necesitaReposicion()) {
                s += insumos[i] + "\n";
                hay = true;
            }
        }
        if (!hay) s += "(ninguno)\n";
        return s;
    }
}
