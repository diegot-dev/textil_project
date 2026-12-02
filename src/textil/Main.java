package textil;

import javax.swing.*;
import java.awt.Component;

public class Main {

    private static final int MAX_INTENTOS = 3;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SistemaTextil sistema = new SistemaTextil();
            Empleado e = pedirLogin(null, sistema, "Acceso al Sistema Textil");
            if (e != null) new Interfaz(sistema, e).setVisible(true);
        });
    }

    /**
     * Pide usuario y contraseña (máximo 3 intentos).
     * Devuelve el empleado, o null si canceló o se equivocó 3 veces.
     * También se usa desde la ventana principal para "Cambiar de usuario".
     */
    public static Empleado pedirLogin(Component padre, SistemaTextil sistema, String titulo) {
        for (int intento = 1; intento <= MAX_INTENTOS; intento++) {
            JTextField usuario = new JTextField();
            JPasswordField clave = new JPasswordField();
            Object[] campos = {"Usuario:", usuario, "Contraseña:", clave};
            int op = JOptionPane.showConfirmDialog(padre, campos, titulo, JOptionPane.OK_CANCEL_OPTION);
            if (op != JOptionPane.OK_OPTION) return null;

            Empleado e = sistema.login(usuario.getText().trim(), new String(clave.getPassword()));
            if (e != null) return e;

            int quedan = MAX_INTENTOS - intento;
            String msg = quedan > 0
                    ? "Usuario o contraseña incorrectos. Intentos restantes: " + quedan
                    : "Demasiados intentos fallidos";
            JOptionPane.showMessageDialog(padre, msg, "Acceso denegado", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }
}
