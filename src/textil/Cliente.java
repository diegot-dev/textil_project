package textil;

public abstract class Cliente implements Descontable {

    protected String documento, nombre, telefono, correo, direccion, tipo;

    public Cliente(String d, String n, String t, String c, String dir, String tipo) {
        documento=d;
        nombre=n;
        telefono=t;
        correo=c;
        direccion=dir;
        this.tipo=tipo;
    }

    public String getDocumento() {
        return documento;
    }
    public String getNombre() {
        return nombre;
    }
    public String getTipo() {
        return tipo;
    }

    @Override public String toString() {
        return documento+" | "+nombre+" | "+tipo+" | "+telefono;
    }

}
