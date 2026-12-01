package textil;

import java.time.LocalDate;

/** Almacén temporal en memoria mediante arreglos de objetos, como exige el proyecto. */

public class SistemaTextil {

    public Empleado[] empleados=new Empleado[100];
    public Prenda[] prendas=new Prenda[200];
    public Cliente[] clientes=new Cliente[200];
    public Tela[] telas=new Tela[200];
    public Insumo[] insumos=new Insumo[200];
    public Servicio[] servicios=new Servicio[100];
    public Pedido[] pedidos=new Pedido[300];

    public int nEmpleados, nPrendas, nClientes, nTelas, nInsumos, nServicios, nPedidos;
    private int correlativoPedido=1;

    public SistemaTextil() {
        cargarDatosDemo();
    }

    private void cargarDatosDemo() {
        empleados[nEmpleados++]=new Empleado("00000001", "Administrador", "General", "admin", "admin123", "Administrador");
        empleados[nEmpleados++]=new Empleado("00000002", "Ejecutivo", "Ventas", "ventas", "1234", "Ejecutivo de Ventas");
        empleados[nEmpleados++]=new Empleado("00000003", "Jefe", "Produccion", "produccion", "1234", "Jefe de Producción");
        telas[nTelas++]=new Tela("T001", "Jersey Algodón Pima", "Negro", 800, 18.5);
        telas[nTelas++]=new Tela("T002", "Denim", "Azul", 500, 24);
        telas[nTelas++]=new Tela("T003", "Taslan", "Azul marino", 350, 16);
        insumos[nInsumos++]=new Insumo("I001", "Hilo", 5000, 500, 0.08);
        insumos[nInsumos++]=new Insumo("I002", "Cierres", 600, 100, 1.8);
        insumos[nInsumos++]=new Insumo("I003", "Botones", 2000, 300, 0.25);
        servicios[nServicios++]=new Servicio("Estampado", 3.5);
        servicios[nServicios++]=new Servicio("Bordado de logo", 5.0);
        servicios[nServicios++]=new Servicio("Empaque personalizado", 1.2);

        prendas[nPrendas++]=new Polo("P001", "Polo básico", "Jersey Algodón Pima", 0.65, 0.70, 0.78, 0.85, 18, 25, 18.5, 5, "Activo");
        prendas[nPrendas++]=new Jean("J001", "Jean clásico", "Denim", 1.25, 1.35, 1.45, 1.55, 45, 65, 24, 14, 4, "Activo");
        prendas[nPrendas++]=new Casaca("C001", "Casaca urbana", "Taslan", 1.5, 1.6, 1.75, 1.9, 55, 95, 16, 22, 8, 6, "Activo");
        clientes[nClientes++]=new Minorista("11111111", "Cliente Minorista", "999111111", "cliente@mail.com", "Lima");
        clientes[nClientes++]=new Mayorista("22222222", "Tienda Gamarra", "999222222", "tienda@mail.com", "La Victoria");
    }

    public Empleado login(String u, String p) {
        for(int i=0;i<nEmpleados;i++)if(empleados[i].getUsuario().equals(u)&&empleados[i].getClave().equals(p))return empleados[i];
        return null;
    }

    public void agregarEmpleado(Empleado e) {
        for(int i=0;i<nEmpleados;i++)if(empleados[i].getDni().equals(e.getDni())||empleados[i].getUsuario().equals(e.getUsuario()))throw new IllegalArgumentException("DNI o usuario ya registrado");
        empleados[nEmpleados++]=e;
    }

    public void agregarPrenda(Prenda p) {
        for(int i=0;i<nPrendas;i++)if(prendas[i].getCodigo().equals(p.getCodigo()))throw new IllegalArgumentException("Código de prenda duplicado");
        prendas[nPrendas++]=p;
    }

    public void agregarCliente(Cliente c) {
        for(int i=0;i<nClientes;i++)if(clientes[i].getDocumento().equals(c.getDocumento()))throw new IllegalArgumentException("Documento ya registrado");
        clientes[nClientes++]=c;
    }

    public void agregarTela(Tela t) {
        for(int i=0;i<nTelas;i++)if(telas[i].getCodigo().equals(t.getCodigo()))throw new IllegalArgumentException("Código duplicado");
        telas[nTelas++]=t;
    }

    public void agregarInsumo(Insumo x) {
        for(int i=0;i<nInsumos;i++)if(insumos[i].getCodigo().equals(x.getCodigo()))throw new IllegalArgumentException("Código duplicado");
        insumos[nInsumos++]=x;
    }

    public Pedido registrarPedido(Cliente c, LocalDate entrega, DetallePedido[] ds, int cantidad, boolean logo) {
        if(cantidad<1)throw new IllegalArgumentException("Agregue detalles al pedido");
        Pedido p=new Pedido(correlativoPedido++, c, entrega, logo);
        int total=0;
        for(int i=0;i<cantidad;i++) {
            if(!ds[i].prenda.getEstado().equals("Activo"))throw new IllegalArgumentException("La prenda "+ds[i].prenda.getNombre()+" está descontinuada");
            p.agregar(ds[i]);
            total+=ds[i].cantidad;
            Tela tela=buscarTela(ds[i].prenda.getTela());
            double requerido=ds[i].metros();
            if(tela==null||tela.getStock()<requerido)throw new IllegalArgumentException("Tela insuficiente: "+ds[i].prenda.getTela()+". Requiere "+String.format("%.2f", requerido)+" m");
        }
        if(total<50)throw new IllegalArgumentException("El pedido debe tener mínimo 50 prendas");
        if(entrega.isBefore(LocalDate.now().plusDays(7)))throw new IllegalArgumentException("La entrega debe ser dentro de al menos 7 días");
        p.cambiarEstado("Registrado");
        pedidos[nPedidos++]=p;
        return p;
    }

    public Tela buscarTela(String nombre) {
        for(int i=0;i<nTelas;i++)if(telas[i].getTipo().equalsIgnoreCase(nombre))return telas[i];
        return null;
    }

    public void cambiarEstado(Pedido p, String estado) {
        if(estado.equals("Confirmado")) {
            p.setAdelanto(p.total()*0.5);
        }
        if(estado.equals("En Corte")) {
            for(DetallePedido d:p.detalles) {
                Tela t=buscarTela(d.prenda.getTela());
                t.descontar(d.metros());
            }
        }
        p.cambiarEstado(estado);
    }

    public String reporteStock() {
        String s="TELAS POR DEBAJO DE 100 METROS:\n";
        for(int i=0;i<nTelas;i++)if(telas[i].getStock()<100)s+=telas[i]+"\n";
        s+="\nINSUMOS POR DEBAJO DEL MÍNIMO:\n";
        for(int i=0;i<nInsumos;i++)if(insumos[i].stock<insumos[i].stockMinimo)s+=insumos[i]+"\n";
        return s;
    }

}
