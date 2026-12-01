package textil;

public class Insumo {
    String codigo, nombre;
    int stock, stockMinimo;
    double costo;
    public Insumo(String c, String n, int s, int min, double costo) {
        codigo=c;
        nombre=n;
        stock=s;
        stockMinimo=min;
        this.costo=costo;
    }
    public String getCodigo() {
        return codigo;
    }
    public int getStock() {
        return stock;
    }
    public void descontar(int q) {
        if(q>stock)throw new IllegalArgumentException("Stock insuficiente de "+nombre);
        stock-=q;
    }
    public String toString() {
        return codigo+" | "+nombre+" | Stock: "+stock+" | Mínimo: "+stockMinimo+(stock<stockMinimo?"  [REPOSICIÓN]":"");
    }
}
