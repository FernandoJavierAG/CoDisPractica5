package alvarezferro.codis.Cliente.UI;

import java.rmi.RemoteException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

import alvarezferro.codis.API.SignUpHandlerInterface;
import alvarezferro.codis.API.Excepciones.ForbiddenActionException;
import alvarezferro.codis.API.Excepciones.ServerException;

public class VentanaRegistro extends JDialog {
    SignUpHandlerInterface servidor;
    JLabel etiquetaUsuario,etiquetaContrasena,etiquetaRepetirContrasena;
    JTextField campoUsuario;
    JPasswordField campoContrasena,campoRepetirContrasena;
    JButton botonConfirmacion;


    public VentanaRegistro(SignUpHandlerInterface servidor) {
        super((JFrame) null, true);

        this.servidor = servidor;
        //Se inicializan las características generales de la ventana
        setTitle("Registro");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();

        //Configuraciones globales de anchura y espaciado
        c.insets = new Insets(5,10,5,10);
        c.fill=GridBagConstraints.HORIZONTAL;

        //Primera fila: Usuario
        etiquetaUsuario = new JLabel();
        etiquetaUsuario.setText("Usuario: ");
        c.gridx = 0;
        c.gridy = 0;
        add(etiquetaUsuario,c);
        c.gridx = 1;
        c.gridy = 0;
        campoUsuario = new JTextField();
        add(campoUsuario,c);

        //Segunda fila: Contraseña
        etiquetaContrasena = new JLabel();
        etiquetaContrasena.setText("Contraseña: ");
        c.gridx = 0;
        c.gridy = 1;
        add(etiquetaContrasena,c);
        campoContrasena = new JPasswordField();
        c.gridx = 1;
        c.gridy = 1;
        add(campoContrasena,c);

        //Tercera fila: Repetir contraseña
        etiquetaRepetirContrasena = new JLabel();
        etiquetaRepetirContrasena.setText("Repetir contraseña: ");
        c.gridx = 0;
        c.gridy = 2;
        add(etiquetaRepetirContrasena,c);
        campoRepetirContrasena = new JPasswordField();
        c.gridx = 1;
        c.gridy = 2;
        add(campoRepetirContrasena,c);

        //Cuarta fila: Botón de confirmación
        botonConfirmacion = new JButton();
        botonConfirmacion.setText("Registrarse");
        c.gridx = 1;
        c.gridy = 3;
        botonConfirmacion.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(campoUsuario.getText().isBlank() || (new String(campoContrasena.getPassword())).isBlank()) 
                    return;
                String contrasena = new String(campoContrasena.getPassword());
                String contrasenaRepetida = new String(campoRepetirContrasena.getPassword());
                if(contrasena.equals(contrasenaRepetida))
                    inscribirUsuario(campoUsuario.getText(),contrasena);
                else
                    JOptionPane.showMessageDialog(null,"Las contraseñas no son iguales"); 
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

    private void inscribirUsuario(String userName, String password) {
        try {
            servidor.inscribirUsuario(userName, password); 
            JOptionPane.showMessageDialog(null,"Registro realizado con éxito");           
            this.dispose();
        } catch (RemoteException | ServerException err) {
            JOptionPane.showMessageDialog(null, "Error al conectar cliente:\n\t"+err.getMessage());
        } catch (ForbiddenActionException err) {
            JOptionPane.showMessageDialog(null, "Accion no permitida:\n\t"+err.getMessage());
            return;
        }
        
        return;
        
    }
}
