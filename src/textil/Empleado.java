package textil;

public class Empleado {

    private String dni, nombres, apellidos, usuario, clave, rol;

    public Empleado(String dni, String nombres, String apellidos, String usuario, String clave, String rol) {

        this.dni=dni;
        this.nombres=nombres;
        this.apellidos=apellidos;
        this.usuario=usuario;
        this.clave=clave;
        this.rol=rol;

    }

    public String getDni() {
        return dni;
    }
    public String getUsuario() {
        return usuario;
    }
    public String getClave() {
        return clave;
    }

    public String getRol() {
        return rol;
    }
    public String getNombreCompleto() {
        return nombres+" "+apellidos;
    }

    public void actualizar(String nombres, String apellidos, String usuario, String clave, String rol) {
        this.nombres=nombres;
        this.apellidos=apellidos;
        this.usuario=usuario;
        this.clave=clave;
        this.rol=rol;
    }

    @Override public String toString() {
        return dni+" | "+getNombreCompleto()+" | "+usuario+" | "+rol;
    }

}
