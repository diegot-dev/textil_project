package textil;

public class Empleado {

    public static final String ROL_ADMIN = "Administrador";
    public static final String ROL_VENTAS = "Ejecutivo de Ventas";
    public static final String ROL_PRODUCCION = "Jefe de Producción";
    public static final String[] ROLES = {ROL_ADMIN, ROL_VENTAS, ROL_PRODUCCION};

    private String dni, nombres, apellidos, usuario, clave, rol;

    public Empleado(String dni, String nombres, String apellidos, String usuario, String clave, String rol) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.usuario = usuario;
        this.clave = clave;
        this.rol = rol;
    }

    public String getDni() {
        return dni;
    }

    public String getUsuario() {
        return usuario;
    }

    /** Compara la contraseña sin necesidad de entregarla a otras clases. */
    public boolean claveCorrecta(String c) {
        return clave.equals(c);
    }

    public String getRol() {
        return rol;
    }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    public void actualizar(String nombres, String apellidos, String usuario, String clave, String rol) {
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.usuario = usuario;
        this.clave = clave;
        this.rol = rol;
    }

    @Override
    public String toString() {
        return dni + " | " + getNombreCompleto() + " | " + usuario + " | " + rol;
    }
}
