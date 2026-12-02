package textil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Interfaz extends JFrame {

    private static final String CANCELADO = "Operación cancelada";

    private SistemaTextil sistema;
    private Empleado usuario;
    private JTabbedPane tabs;

    // Modelos de las tablas. Quedan en null si el rol no tiene esa pestaña.
    private DefaultTableModel mEmpleados, mPrendas, mClientes, mTelas, mInsumos, mPedidos, mProduccion;

    public Interfaz(SistemaTextil s, Empleado e) {
        sistema = s;
        usuario = e;
        setTitle("Sistema de Gestión Textil - Gamarra");
        setSize(1050, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        construir();
    }

    private void construir() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(35, 83, 62));
        JLabel titulo = new JLabel("  SISTEMA DE GESTIÓN TEXTIL     |     " + usuario.getNombreCompleto() + " - " + usuario.getRol());
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        JButton cambiar = new JButton("Cambiar de usuario");
        cambiar.addActionListener(e -> cambiarUsuario());
        JPanel derecha = new JPanel();
        derecha.setOpaque(false);
        derecha.add(cambiar);
        top.add(titulo, BorderLayout.CENTER);
        top.add(derecha, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        String rol = usuario.getRol();
        if (rol.equals(Empleado.ROL_ADMIN)) {
            tabs.add("Empleados", panelEmpleados());
            tabs.add("Prendas", panelPrendas());
            tabs.add("Inventario", panelInventario());
            tabs.add("Clientes", panelClientes());
            tabs.add("Pedidos", panelPedidos());
            tabs.add("Reportes", panelReportes());
        } else if (rol.equals(Empleado.ROL_VENTAS)) {
            tabs.add("Clientes", panelClientes());
            tabs.add("Pedidos", panelPedidos());
            tabs.add("Reportes", panelReportes());
        } else {
            tabs.add("Producción", panelProduccion());
            tabs.add("Inventario", panelInventario());
        }
        // Al cambiar de pestaña se actualizan las tablas (por ejemplo, el stock de tela)
        tabs.addChangeListener(e -> refrescar());
        add(tabs, BorderLayout.CENTER);
    }

    /**
     * Pide las credenciales del nuevo usuario. Si son correctas, abre su ventana y cierra la actual.
     * Si cancela o se equivoca, la sesión actual sigue abierta. Los datos del sistema no se pierden.
     */
    private void cambiarUsuario() {
        Empleado nuevo = Main.pedirLogin(this, sistema, "Cambiar de usuario");
        if (nuevo == null) return;
        new Interfaz(sistema, nuevo).setVisible(true);
        dispose();
    }

    private void refrescar() {
        if (mEmpleados != null) actualizarEmpleados();
        if (mPrendas != null) actualizarPrendas();
        if (mClientes != null) actualizarClientes();
        if (mTelas != null) actualizarInventario();
        if (mPedidos != null) actualizarPedidos();
        if (mProduccion != null) actualizarProduccion();
    }

    private JPanel base() {
        return new JPanel(new BorderLayout(8, 8));
    }

    private DefaultTableModel modelo(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    // ---------- Empleados ----------

    private JPanel panelEmpleados() {
        mEmpleados = modelo("DNI", "Nombre", "Usuario", "Rol");
        JPanel p = base();
        p.add(new JScrollPane(new JTable(mEmpleados)));
        JButton b = new JButton("Registrar empleado");
        b.addActionListener(e -> {
            try {
                String dni = ask("DNI"), nom = ask("Nombres"), ape = ask("Apellidos"), u = ask("Usuario");
                String cl = askClave("Contraseña");
                String r = elegir("Rol", Empleado.ROLES, Empleado.ROL_VENTAS);
                sistema.agregarEmpleado(new Empleado(dni, nom, ape, u, cl, r));
                actualizarEmpleados();
            } catch (Exception ex) {
                error(ex);
            }
        });
        p.add(b, BorderLayout.SOUTH);
        actualizarEmpleados();
        return p;
    }

    private void actualizarEmpleados() {
        mEmpleados.setRowCount(0);
        for (int i = 0; i < sistema.nEmpleados; i++) {
            Empleado x = sistema.empleados[i];
            mEmpleados.addRow(new Object[]{x.getDni(), x.getNombreCompleto(), x.getUsuario(), x.getRol()});
        }
    }

    // ---------- Prendas ----------

    private JPanel panelPrendas() {
        mPrendas = modelo("Código", "Nombre", "Tipo", "Tela", "Precio", "Estado");
        JTable t = new JTable(mPrendas);
        JPanel p = base();
        p.add(new JScrollPane(t));
        JButton b = new JButton("Registrar modelo");
        b.addActionListener(e -> {
            try {
                if (sistema.nTelas == 0) throw new IllegalStateException("Registre una tela en Inventario primero");
                String cod = ask("Código"), nom = ask("Nombre");
                String tipo = elegir("Tipo", new String[]{"Polo", "Jean", "Casaca"}, "Polo");
                String[] tiposTela = new String[sistema.nTelas];
                for (int i = 0; i < tiposTela.length; i++) tiposTela[i] = sistema.telas[i].getTipo();
                String tela = elegir("Tela principal", tiposTela, tiposTela[0]);
                double cs = num("Consumo talla S"), cm = num("Consumo talla M"), cl = num("Consumo talla L"), cxl = num("Consumo talla XL");
                int min = entero("Minutos de confección");
                double pv = num("Precio de venta"), ct = num("Costo por metro"), cc = num("Costo de costura");
                Prenda nueva;
                if (tipo.equals("Polo")) {
                    nueva = new Polo(cod, nom, tela, cs, cm, cl, cxl, min, pv, ct, cc, Prenda.ACTIVO);
                } else if (tipo.equals("Jean")) {
                    nueva = new Jean(cod, nom, tela, cs, cm, cl, cxl, min, pv, ct, cc, num("Costo de lavado"), Prenda.ACTIVO);
                } else {
                    nueva = new Casaca(cod, nom, tela, cs, cm, cl, cxl, min, pv, ct, cc, num("Costo de forro"), num("Costo de avíos"), Prenda.ACTIVO);
                }
                sistema.agregarPrenda(nueva);
                actualizarPrendas();
            } catch (Exception ex) {
                error(ex);
            }
        });
        JButton d = new JButton("Descontinuar seleccionado");
        d.addActionListener(e -> {
            int fila = t.getSelectedRow();
            if (fila < 0) {
                error(new IllegalArgumentException("Seleccione una prenda"));
                return;
            }
            sistema.prendas[fila].setEstado(Prenda.DESCONTINUADO);
            actualizarPrendas();
        });
        JPanel bs = new JPanel();
        bs.add(b);
        bs.add(d);
        p.add(bs, BorderLayout.SOUTH);
        actualizarPrendas();
        return p;
    }

    private void actualizarPrendas() {
        mPrendas.setRowCount(0);
        for (int i = 0; i < sistema.nPrendas; i++) {
            Prenda x = sistema.prendas[i];
            mPrendas.addRow(new Object[]{x.getCodigo(), x.getNombre(), x.getTipo(), x.getTela(), String.format("%.2f", x.getPrecioVenta()), x.getEstado()});
        }
    }

    // ---------- Clientes ----------

    private JPanel panelClientes() {
        mClientes = modelo("Documento", "Nombre/Razón social", "Tipo", "Teléfono");
        JPanel p = base();
        p.add(new JScrollPane(new JTable(mClientes)));
        JButton b = new JButton("Registrar cliente");
        b.addActionListener(e -> {
            try {
                String doc = ask("DNI o RUC"), nom = ask("Nombres o razón social"), tel = ask("Teléfono"), correo = ask("Correo"), dir = ask("Dirección");
                String tipo = elegir("Tipo", new String[]{"Minorista", "Mayorista", "Institucional"}, "Minorista");
                Cliente c;
                if (tipo.equals("Minorista")) c = new Minorista(doc, nom, tel, correo, dir);
                else if (tipo.equals("Mayorista")) c = new Mayorista(doc, nom, tel, correo, dir);
                else c = new Institucional(doc, nom, tel, correo, dir);
                sistema.agregarCliente(c);
                actualizarClientes();
            } catch (Exception ex) {
                error(ex);
            }
        });
        p.add(b, BorderLayout.SOUTH);
        actualizarClientes();
        return p;
    }

    private void actualizarClientes() {
        mClientes.setRowCount(0);
        for (int i = 0; i < sistema.nClientes; i++) {
            Cliente x = sistema.clientes[i];
            mClientes.addRow(new Object[]{x.getDocumento(), x.getNombre(), x.getTipo(), x.getTelefono()});
        }
    }

    // ---------- Inventario ----------

    private JPanel panelInventario() {
        mTelas = modelo("Código", "Tipo de tela", "Color", "Stock (m)", "Costo/m");
        mInsumos = modelo("Código", "Insumo", "Stock", "Mínimo");
        JTabbedPane sub = new JTabbedPane();
        sub.add("Telas", new JScrollPane(new JTable(mTelas)));
        sub.add("Insumos", new JScrollPane(new JTable(mInsumos)));
        JPanel p = base();
        p.add(sub);
        JButton bt = new JButton("Agregar tela");
        JButton bi = new JButton("Agregar insumo");
        bt.addActionListener(e -> {
            try {
                sistema.agregarTela(new Tela(ask("Código"), ask("Tipo de tela"), ask("Color"), num("Metros en stock"), num("Costo por metro")));
                actualizarInventario();
            } catch (Exception ex) {
                error(ex);
            }
        });
        bi.addActionListener(e -> {
            try {
                sistema.agregarInsumo(new Insumo(ask("Código"), ask("Nombre"), entero("Stock"), entero("Stock mínimo"), num("Costo unitario")));
                actualizarInventario();
            } catch (Exception ex) {
                error(ex);
            }
        });
        JPanel bs = new JPanel();
        bs.add(bt);
        bs.add(bi);
        p.add(bs, BorderLayout.SOUTH);
        actualizarInventario();
        return p;
    }

    private void actualizarInventario() {
        mTelas.setRowCount(0);
        for (int i = 0; i < sistema.nTelas; i++) {
            Tela x = sistema.telas[i];
            mTelas.addRow(new Object[]{x.getCodigo(), x.getTipo(), x.getColor(), String.format("%.2f", x.getStock()), x.getCostoMetro()});
        }
        mInsumos.setRowCount(0);
        for (int i = 0; i < sistema.nInsumos; i++) {
            Insumo x = sistema.insumos[i];
            mInsumos.addRow(new Object[]{x.getCodigo(), x.getNombre(), x.getStock(), x.getStockMinimo()});
        }
    }

    // ---------- Pedidos (ventas) ----------

    private JPanel panelPedidos() {
        mPedidos = modelo("N°", "Cliente", "Cantidad", "Estado", "Entrega", "Total S/");
        JPanel p = base();
        p.add(new JScrollPane(new JTable(mPedidos)));
        JButton b = new JButton("Registrar pedido");
        b.addActionListener(e -> {
            try {
                if (sistema.nClientes == 0 || sistema.nPrendas == 0) throw new IllegalStateException("Registre clientes y prendas primero");

                String[] cs = new String[sistema.nClientes];
                for (int i = 0; i < cs.length; i++) cs[i] = sistema.clientes[i].getDocumento() + " - " + sistema.clientes[i].getNombre();
                Cliente cliente = sistema.clientes[posicion(cs, elegir("Cliente", cs, cs[0]))];

                LocalDate fecha = LocalDate.parse(ask("Fecha de entrega (AAAA-MM-DD)"));

                String[] ps = new String[sistema.nPrendas];
                for (int i = 0; i < ps.length; i++) {
                    Prenda x = sistema.prendas[i];
                    ps[i] = x.getCodigo() + " - " + x.getNombre() + " (" + x.getEstado() + ")";
                }
                Prenda prenda = sistema.prendas[posicion(ps, elegir("Modelo", ps, ps[0]))];

                String talla = elegir("Talla", new String[]{"S", "M", "L", "XL"}, "M");
                String color = ask("Color");
                int cantidad = entero("Cantidad de prendas");
                boolean logo = JOptionPane.showConfirmDialog(this, "¿Incluye logo?", "Logo", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;

                DetallePedido[] detalles = {new DetallePedido(prenda, talla, color, cantidad)};
                Pedido pedido = sistema.registrarPedido(cliente, fecha, detalles, logo);
                actualizarPedidos();
                JOptionPane.showMessageDialog(this, "Pedido registrado: " + pedido + "\nTotal estimado: S/ " + String.format("%.2f", pedido.total()));
            } catch (Exception ex) {
                error(ex);
            }
        });
        p.add(b, BorderLayout.SOUTH);
        actualizarPedidos();
        return p;
    }

    private void actualizarPedidos() {
        mPedidos.setRowCount(0);
        for (int i = 0; i < sistema.nPedidos; i++) {
            Pedido x = sistema.pedidos[i];
            mPedidos.addRow(new Object[]{x.getNumero(), x.getCliente().getNombre(), x.cantidad(), x.getEstado(), x.getEntrega(), String.format("%.2f", x.total())});
        }
    }

    // ---------- Producción ----------

    private JPanel panelProduccion() {
        mProduccion = modelo("N°", "Cliente", "Cantidad", "Estado", "Entrega");
        JTable t = new JTable(mProduccion);
        JPanel p = base();
        p.add(new JScrollPane(t));
        JButton b = new JButton("Avanzar etapa del pedido seleccionado");
        b.addActionListener(e -> {
            try {
                int fila = t.getSelectedRow();
                if (fila < 0) throw new IllegalArgumentException("Seleccione un pedido");
                Pedido pedido = sistema.pedidos[fila];
                String siguiente = pedido.siguienteEtapa();
                if (siguiente == null) throw new IllegalStateException("El pedido ya está cerrado");
                String nuevo = elegir("Nuevo estado", new String[]{siguiente, Pedido.CANCELADO}, siguiente);
                sistema.cambiarEstado(pedido, nuevo);
                refrescar(); // también actualiza el stock de tela en Inventario
                JOptionPane.showMessageDialog(this, "Historial: " + pedido.historial());
            } catch (Exception ex) {
                error(ex);
            }
        });
        p.add(b, BorderLayout.SOUTH);
        actualizarProduccion();
        return p;
    }

    private void actualizarProduccion() {
        mProduccion.setRowCount(0);
        for (int i = 0; i < sistema.nPedidos; i++) {
            Pedido x = sistema.pedidos[i];
            mProduccion.addRow(new Object[]{x.getNumero(), x.getCliente().getNombre(), x.cantidad(), x.getEstado(), x.getEntrega()});
        }
    }

    // ---------- Reportes ----------

    private JPanel panelReportes() {
        JPanel p = base();
        JTextArea area = new JTextArea();
        area.setEditable(false);
        JButton b = new JButton("Generar reporte de stock");
        b.addActionListener(e -> area.setText(sistema.reporteStock()));
        p.add(b, BorderLayout.NORTH);
        p.add(new JScrollPane(area));
        return p;
    }

    // ---------- Ayudas para pedir datos ----------

    private String ask(String s) {
        String x = JOptionPane.showInputDialog(this, s);
        if (x == null) throw new IllegalArgumentException(CANCELADO);
        if (x.trim().isEmpty()) throw new IllegalArgumentException("El campo " + s + " es obligatorio");
        return x.trim();
    }

    /** Igual que ask, pero oculta lo que se escribe (para contraseñas). */
    private String askClave(String s) {
        JPasswordField campo = new JPasswordField();
        int op = JOptionPane.showConfirmDialog(this, new Object[]{s + ":", campo}, s, JOptionPane.OK_CANCEL_OPTION);
        if (op != JOptionPane.OK_OPTION) throw new IllegalArgumentException(CANCELADO);
        String clave = new String(campo.getPassword());
        if (clave.trim().isEmpty()) throw new IllegalArgumentException("El campo " + s + " es obligatorio");
        return clave;
    }

    private double num(String s) {
        String texto = ask(s);
        double x;
        try {
            x = Double.parseDouble(texto);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + s + " debe ser un número");
        }
        if (x < 0) throw new IllegalArgumentException("El campo " + s + " no puede ser negativo");
        return x;
    }

    private int entero(String s) {
        String texto = ask(s);
        int x;
        try {
            x = Integer.parseInt(texto);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + s + " debe ser un número entero");
        }
        if (x < 0) throw new IllegalArgumentException("El campo " + s + " no puede ser negativo");
        return x;
    }

    /** Muestra una lista para elegir. Si cancela, corta la operación. */
    private String elegir(String titulo, String[] opciones, String porDefecto) {
        String r = (String) JOptionPane.showInputDialog(this, titulo, titulo, JOptionPane.QUESTION_MESSAGE, null, opciones, porDefecto);
        if (r == null) throw new IllegalArgumentException(CANCELADO);
        return r;
    }

    private int posicion(String[] lista, String valor) {
        for (int i = 0; i < lista.length; i++) {
            if (lista[i].equals(valor)) return i;
        }
        return -1;
    }

    private void error(Exception e) {
        String msg = e.getMessage();
        if (e instanceof DateTimeParseException) msg = "La fecha debe tener el formato AAAA-MM-DD";
        if (msg == null) msg = "Ocurrió un error inesperado";
        if (msg.equals(CANCELADO)) return; // si canceló, no se muestra ningún mensaje
        JOptionPane.showMessageDialog(this, msg, "Validación", JOptionPane.ERROR_MESSAGE);
    }
}
