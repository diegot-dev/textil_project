package textil;

public abstract class Cliente implements Descontable {

    private String documento, nombre, telefono, correo, direccion, tipo;

    public Cliente(String d, String n, String t, String c, String dir, String tipo) {
        documento = d;
        nombre = n;
        telefono = t;
        correo = c;
        direccion = dir;
        this.tipo = tipo;
    }

    public String getDocumento() {
        return documento;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTipo() {
        return tipo;
    }

    @Override
    public String toString() {
        return documento + " | " + nombre + " | " + tipo + " | " + telefono;
    }
}
