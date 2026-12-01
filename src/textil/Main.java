package textil;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(()-> {
            SistemaTextil sistema=new SistemaTextil();
            JTextField usuario=new JTextField();
            JPasswordField clave=new JPasswordField();
            Object[] campos= {
                "Usuario:", usuario, "Contraseña:", clave
            };
            int op=JOptionPane.showConfirmDialog(null, campos, "Acceso al Sistema Textil", JOptionPane.OK_CANCEL_OPTION);
            if(op!=JOptionPane.OK_OPTION)return;
            Empleado e=sistema.login(usuario.getText().trim(), new String(clave.getPassword()));
            if(e==null) {
                JOptionPane.showMessageDialog(null, "Usuario o contraseña incorrectos", "Acceso denegado", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new Interfaz(sistema, e).setVisible(true);
        });
    }

}
