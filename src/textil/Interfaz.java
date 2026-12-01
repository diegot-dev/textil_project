package textil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Interfaz extends JFrame {

    private SistemaTextil sistema;
    private Empleado usuario;
    private JTabbedPane tabs;

    public Interfaz(SistemaTextil s, Empleado e) {
        sistema=s;
        usuario=e;
        setTitle("Sistema de Gestión Textil - Gamarra");
        setSize(1050, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        construir();
    }

    private void construir() {
        JPanel top=new JPanel(new BorderLayout());
        top.setBackground(new Color(35, 83, 62));
        JLabel titulo=new JLabel("  SISTEMA DE GESTIÓN TEXTIL     |     "+usuario.getNombreCompleto()+" - "+usuario.getRol());
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        top.add(titulo);
        add(top, BorderLayout.NORTH);
        tabs=new JTabbedPane();
        String rol=usuario.getRol();
        if(rol.equals("Administrador")) {
            tabs.add("Empleados", panelEmpleados());
            tabs.add("Prendas", panelPrendas());
            tabs.add("Inventario", panelInventario());
            tabs.add("Clientes", panelClientes());
            tabs.add("Pedidos", panelPedidos());
            tabs.add("Reportes", panelReportes());
        } else if(rol.equals("Ejecutivo de Ventas")) {
            tabs.add("Clientes", panelClientes());
            tabs.add("Pedidos", panelPedidos());
            tabs.add("Reportes", panelReportes());
        } else {
            tabs.add("Producción", panelProduccion());
            tabs.add("Inventario", panelInventario());
        }
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel base() {
        return new JPanel(new BorderLayout(8, 8));
    }

    private DefaultTableModel modelo(String... cols) {
        return new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private JPanel panelEmpleados() {
        DefaultTableModel m=modelo("DNI", "Nombre", "Usuario", "Rol");
        JTable t=new JTable(m);
        actualizarEmpleados(m);
        JPanel p=base();
        p.add(new JScrollPane(t));
        JButton b=new JButton("Registrar empleado");
        b.addActionListener(e-> {
            try {
                String dni=ask("DNI"), nom=ask("Nombres"), ape=ask("Apellidos"), u=ask("Usuario"), cl=ask("Contraseña");
                String[] roles= {
                    "Administrador", "Ejecutivo de Ventas", "Jefe de Producción"
                };
                String r=(String)JOptionPane.showInputDialog(this, "Rol", "Rol", 3, null, roles, roles[1]);
                if(r==null)return;
                sistema.agregarEmpleado(new Empleado(dni, nom, ape, u, cl, r));
                actualizarEmpleados(m);
            } catch(Exception ex) {
                error(ex);
            }
        });
        p.add(b, BorderLayout.SOUTH);
        return p;
    }

    private void actualizarEmpleados(DefaultTableModel m) {
        m.setRowCount(0);
        for(int i=0;i<sistema.nEmpleados;i++) {
            Empleado x=sistema.empleados[i];
            m.addRow(new Object[] {
                x.getDni(), x.getNombreCompleto(), x.getUsuario(), x.getRol()
            });
        }
    }

    private JPanel panelPrendas() {
        DefaultTableModel m=modelo("Código", "Nombre", "Tipo", "Tela", "Precio", "Estado");
        JTable t=new JTable(m);
        actualizarPrendas(m);
        JPanel p=base();
        p.add(new JScrollPane(t));
        JButton b=new JButton("Registrar modelo");
        b.addActionListener(e-> {
            try {
                String cod=ask("Código"), nom=ask("Nombre"), tipo=(String)JOptionPane.showInputDialog(this, "Tipo", "Prenda", 3, null, new String[] {
                    "Polo", "Jean", "Casaca"
                }, "Polo"), tela=ask("Tela principal (Jersey Algodón Pima / Denim / Taslan)");
                double s=num("Consumo talla S"), mm=num("Consumo talla M"), l=num("Consumo talla L"), xl=num("Consumo talla XL");
                int min=(int)num("Minutos de confección");
                double pv=num("Precio de venta"), ct=num("Costo por metro"), cc=num("Costo de costura");
                Prenda x;
                if(tipo.equals("Polo"))x=new Polo(cod, nom, tela, s, mm, l, xl, min, pv, ct, cc, "Activo");
                else if(tipo.equals("Jean"))x=new Jean(cod, nom, tela, s, mm, l, xl, min, pv, ct, cc, num("Costo de lavado"), "Activo");
                else x=new Casaca(cod, nom, tela, s, mm, l, xl, min, pv, ct, cc, num("Costo de forro"), num("Costo de avíos"), "Activo");
                sistema.agregarPrenda(x);
                actualizarPrendas(m);
            } catch(Exception ex) {
                error(ex);
            }
        });
        JButton d=new JButton("Descontinuar seleccionado");
        d.addActionListener(e-> {
            int r=t.getSelectedRow();
            if(r>=0) {
                sistema.prendas[r].setEstado("Descontinuado");
                actualizarPrendas(m);
            }
        });
        JPanel bs=new JPanel();
        bs.add(b);
        bs.add(d);
        p.add(bs, BorderLayout.SOUTH);
        return p;
    }

    private void actualizarPrendas(DefaultTableModel m) {
        m.setRowCount(0);
        for(int i=0;i<sistema.nPrendas;i++) {
            Prenda x=sistema.prendas[i];
            m.addRow(new Object[] {
                x.getCodigo(), x.getNombre(), x.getTipo(), x.getTela(), x.getPrecioVenta(), x.getEstado()
            });
        }
    }

    private JPanel panelClientes() {
        DefaultTableModel m=modelo("Documento", "Nombre/Razón social", "Tipo", "Teléfono");
        JTable t=new JTable(m);
        actualizarClientes(m);
        JPanel p=base();
        p.add(new JScrollPane(t));
        JButton b=new JButton("Registrar cliente");
        b.addActionListener(e-> {
            try {
                String doc=ask("DNI o RUC"), nom=ask("Nombres o razón social"), tel=ask("Teléfono"), correo=ask("Correo"), dir=ask("Dirección");
                String tipo=(String)JOptionPane.showInputDialog(this, "Tipo", "Cliente", 3, null, new String[] {
                    "Minorista", "Mayorista", "Institucional"
                }, "Minorista");
                if(tipo==null)return;
                Cliente c=tipo.equals("Minorista")?new Minorista(doc, nom, tel, correo, dir):tipo.equals("Mayorista")?new Mayorista(doc, nom, tel, correo, dir):new Institucional(doc, nom, tel, correo, dir);
                sistema.agregarCliente(c);
                actualizarClientes(m);
            } catch(Exception ex) {
                error(ex);
            }
        });
        p.add(b, BorderLayout.SOUTH);
        return p;
    }

    private void actualizarClientes(DefaultTableModel m) {
        m.setRowCount(0);
        for(int i=0;i<sistema.nClientes;i++) {
            Cliente x=sistema.clientes[i];
            m.addRow(new Object[] {
                x.getDocumento(), x.getNombre(), x.getTipo(), x.telefono
            });
        }
    }

    private JPanel panelInventario() {
        DefaultTableModel mt=modelo("Código", "Tipo de tela", "Color", "Stock (m)", "Costo/m");
        DefaultTableModel mi=modelo("Código", "Insumo", "Stock", "Mínimo");
        JTable tt=new JTable(mt), ti=new JTable(mi);
        actualizarInventario(mt, mi);
        JTabbedPane sub=new JTabbedPane();
        sub.add("Telas", new JScrollPane(tt));
        sub.add("Insumos", new JScrollPane(ti));
        JPanel p=base();
        p.add(sub);
        JButton bt=new JButton("Agregar tela"), bi=new JButton("Agregar insumo");
        bt.addActionListener(e-> {
            try {
                sistema.agregarTela(new Tela(ask("Código"), ask("Tipo de tela"), ask("Color"), num("Metros en stock"), num("Costo por metro")));
                actualizarInventario(mt, mi);
            } catch(Exception ex) {
                error(ex);
            }
        });
        bi.addActionListener(e-> {
            try {
                sistema.agregarInsumo(new Insumo(ask("Código"), ask("Nombre"), (int)num("Stock"), (int)num("Stock mínimo"), num("Costo unitario")));
                actualizarInventario(mt, mi);
            } catch(Exception ex) {
                error(ex);
            }
        });
        JPanel bs=new JPanel();
        bs.add(bt);
        bs.add(bi);
        p.add(bs, BorderLayout.SOUTH);
        return p;
    }

    private void actualizarInventario(DefaultTableModel a, DefaultTableModel b) {
        a.setRowCount(0);
        for(int i=0;i<sistema.nTelas;i++) {
            Tela x=sistema.telas[i];
            a.addRow(new Object[] {
                x.codigo, x.tipo, x.color, x.stock, x.costoMetro
            });
        }
        b.setRowCount(0);
        for(int i=0;i<sistema.nInsumos;i++) {
            Insumo x=sistema.insumos[i];
            b.addRow(new Object[] {
                x.codigo, x.nombre, x.stock, x.stockMinimo
            });
        }
    }

    private JPanel panelPedidos() {
        DefaultTableModel m=modelo("N°", "Cliente", "Cantidad", "Estado", "Entrega", "Total S/");
        JTable t=new JTable(m);
        actualizarPedidos(m);
        JPanel p=base();
        p.add(new JScrollPane(t));
        JButton b=new JButton("Registrar pedido");
        b.addActionListener(e-> {
            try {
                if(sistema.nClientes==0||sistema.nPrendas==0)throw new Exception("Registre clientes y prendas primero");
                String[] cs=new String[sistema.nClientes];
                for(int i=0;i<cs.length;i++)cs[i]=sistema.clientes[i].getDocumento()+" - "+sistema.clientes[i].getNombre();
                String sel=(String)JOptionPane.showInputDialog(this, "Cliente", "Nuevo pedido", 3, null, cs, cs[0]);
                if(sel==null)return;
                Cliente c=sistema.clientes[0];
                for(int i=0;i<sistema.nClientes;i++)if(sel.startsWith(sistema.clientes[i].getDocumento()))c=sistema.clientes[i];
                LocalDate fecha=LocalDate.parse(ask("Fecha de entrega (AAAA-MM-DD)"));
                String[] ps=new String[sistema.nPrendas];
                for(int i=0;i<ps.length;i++)ps[i]=sistema.prendas[i].getCodigo()+" - "+sistema.prendas[i].getNombre()+" ("+sistema.prendas[i].getEstado()+")";
                String sp=(String)JOptionPane.showInputDialog(this, "Modelo", "Detalle", 3, null, ps, ps[0]);
                if(sp==null)return;
                Prenda pr=sistema.prendas[0];
                for(int i=0;i<sistema.nPrendas;i++)if(sp.startsWith(sistema.prendas[i].getCodigo()))pr=sistema.prendas[i];
                String talla=(String)JOptionPane.showInputDialog(this, "Talla", "Talla", 3, null, new String[] {
                    "S", "M", "L", "XL"
                }, "M");
                String color=ask("Color" );
                int q=(int)num("Cantidad de prendas");
                boolean logo=JOptionPane.showConfirmDialog(this, "¿Incluye logo?", "Logo", JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
                DetallePedido[] ds= {
                    new DetallePedido(pr, talla, color, q)
                };
                Pedido pedido=sistema.registrarPedido(c, fecha, ds, 1, logo);
                actualizarPedidos(m);
                JOptionPane.showMessageDialog(this, "Pedido registrado: "+pedido+"\nTotal estimado: S/ "+String.format("%.2f", pedido.total()));
            } catch(Exception ex) {
                error(ex);
            }
        });
        p.add(b, BorderLayout.SOUTH);
        return p;
    }

    private void actualizarPedidos(DefaultTableModel m) {
        m.setRowCount(0);
        for(int i=0;i<sistema.nPedidos;i++) {
            Pedido x=sistema.pedidos[i];
            m.addRow(new Object[] {
                x.getNumero(), x.getCliente().getNombre(), x.cantidad(), x.getEstado(), x.getEntrega(), String.format("%.2f", x.total())
            });
        }
    }

    private JPanel panelProduccion() {
        DefaultTableModel m=modelo("N°", "Cliente", "Cantidad", "Estado", "Entrega");
        JTable t=new JTable(m);
        actualizarProduccion(m);
        JPanel p=base();
        p.add(new JScrollPane(t));
        JButton b=new JButton("Avanzar etapa del pedido seleccionado");
        b.addActionListener(e-> {
            try {
                int r=t.getSelectedRow();
                if(r<0)throw new Exception("Seleccione un pedido");
                Pedido x=sistema.pedidos[r];
                String[] estados= {
                    "Confirmado", "En Corte", "En Confección", "En Acabado", "Listo para Despacho", "Entregado", "Cancelado"
                };
                String est=(String)JOptionPane.showInputDialog(this, "Nuevo estado", "Producción", 3, null, estados, estados[0]);
                if(est==null)return;
                sistema.cambiarEstado(x, est);
                actualizarProduccion(m);
                JOptionPane.showMessageDialog(this, "Historial: "+x.historial());
            } catch(Exception ex) {
                error(ex);
            }
        });
        p.add(b, BorderLayout.SOUTH);
        return p;
    }

    private void actualizarProduccion(DefaultTableModel m) {
        m.setRowCount(0);
        for(int i=0;i<sistema.nPedidos;i++) {
            Pedido x=sistema.pedidos[i];
            m.addRow(new Object[] {
                x.getNumero(), x.getCliente().getNombre(), x.cantidad(), x.getEstado(), x.getEntrega()
            });
        }
    }

    private JPanel panelReportes() {
        JPanel p=base();
        JTextArea a=new JTextArea();
        a.setEditable(false);
        JButton b=new JButton("Generar reporte de stock");
        b.addActionListener(e->a.setText(sistema.reporteStock()));
        p.add(b, BorderLayout.NORTH);
        p.add(new JScrollPane(a));
        return p;
    }

    private String ask(String s) {
        String x=JOptionPane.showInputDialog(this, s);
        if(x==null)throw new IllegalArgumentException("Operación cancelada");
        if(x.trim().isEmpty())throw new IllegalArgumentException("El campo "+s+" es obligatorio");
        return x.trim();
    }
    private double num(String s) {
        return Double.parseDouble(ask(s));
    }
    private void error(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Validación", JOptionPane.ERROR_MESSAGE);
    }

}
