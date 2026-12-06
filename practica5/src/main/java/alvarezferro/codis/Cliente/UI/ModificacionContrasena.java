package alvarezferro.codis.Cliente.UI;

import java.rmi.RemoteException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

import alvarezferro.codis.API.SignUpHandlerInterface;
import alvarezferro.codis.API.Excepciones.AuthException;
import alvarezferro.codis.API.Excepciones.ServerException;
import alvarezferro.codis.Cliente.Cliente;

public class ModificacionContrasena extends JDialog {
    SignUpHandlerInterface servidor;
    JLabel etiquetaContrasenaAntigua,etiquetaNuevaContrasena;
    JPasswordField campoContrasenaAntigua,campoNuevaContrasena;
    JButton botonConfirmacion;


    public ModificacionContrasena(SignUpHandlerInterface servidor) {
        super((JFrame) null, true);

        this.servidor = servidor;
        //Se inicializan las características generales de la ventana
        setTitle("Modificación de contraseña");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();

        //Configuraciones globales de anchura y espaciado
        c.insets = new Insets(5,10,5,10);
        c.fill=GridBagConstraints.HORIZONTAL;

        //Primera fila: Contraseña antigua
        etiquetaContrasenaAntigua = new JLabel();
        etiquetaContrasenaAntigua.setText("Contraseña antigua: ");
        c.gridx = 0;
        c.gridy = 0;
        add(etiquetaContrasenaAntigua,c);
        campoContrasenaAntigua = new JPasswordField();
        c.gridx = 1;
        c.gridy = 0;
        add(campoContrasenaAntigua,c);

        //Segunda fila: Nueva contraseña
        etiquetaNuevaContrasena = new JLabel();
        etiquetaNuevaContrasena.setText("Nueva contraseña: ");
        c.gridx = 0;
        c.gridy = 1;
        add(etiquetaNuevaContrasena,c);
        campoNuevaContrasena = new JPasswordField();
        c.gridx = 1;
        c.gridy = 1;
        add(campoNuevaContrasena,c);

        //Tercera fila: Botón de confirmación
        botonConfirmacion = new JButton();
        botonConfirmacion.setText("Cambiar contraseña");
        c.gridx = 1;
        c.gridy = 2;
        botonConfirmacion.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if((new String(campoNuevaContrasena.getPassword())).isBlank())
                    return;
                String contrasenaAntigua = new String(campoContrasenaAntigua.getPassword());
                String nuevaContrasena = new String(campoNuevaContrasena.getPassword());
                if(!contrasenaAntigua.equals(nuevaContrasena))
                    modificarContrasena(contrasenaAntigua,nuevaContrasena);
                else
                    JOptionPane.showMessageDialog(null,"La nueva contraseña debe ser una distinta"); 
            }
        });
        getRootPane().setDefaultButton(botonConfirmacion);
        add(botonConfirmacion,c);

        getRootPane().registerKeyboardAction(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        
        pack();
        setResizable(false);
        setVisible(true);
    }

    private void modificarContrasena(String oldPassword, String newPassword) {

        try {
            servidor.modificarContrasena(Cliente.getUsuario(), oldPassword, newPassword);
            JOptionPane.showMessageDialog(null,"Registro realizado con éxito");           
            this.dispose();
        } catch (RemoteException | ServerException err) {
           JOptionPane.showMessageDialog(null, "Error al conectar cliente:\n\t"+err.getMessage());
        } catch (AuthException err) {
            JOptionPane.showMessageDialog(null, "Error de autenticacion:\n\t"+err.getMessage());
            return;
        }
        
        return;
        
    }
}
