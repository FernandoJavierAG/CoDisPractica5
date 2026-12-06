package alvarezferro.codis.Cliente.UI;

import java.rmi.RemoteException;

import javax.swing.*;

import java.awt.*;
import java.awt.event.*;

import alvarezferro.codis.API.SignUpHandlerInterface;
import alvarezferro.codis.API.Excepciones.AuthException;
import alvarezferro.codis.API.Excepciones.ServerException;
import alvarezferro.codis.Cliente.CallbackHandler;
import alvarezferro.codis.Cliente.Cliente;

public class InicioSesion extends JDialog {
    SignUpHandlerInterface servidor;
    JLabel etiquetaUsuario,etiquetaContrasena;
    JTextField campoUsuario;
    JPasswordField campoContrasena;
    JButton botonConfirmacion,botonRegistro;


    public InicioSesion(SignUpHandlerInterface servidor) {
        super((JFrame) null, true);

        this.servidor = servidor;
        //Se inicializan las características generales de la ventana
        setTitle("Inicio de sesión");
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

        //Tercera fila: Botón de confirmación
        botonConfirmacion = new JButton();
        botonConfirmacion.setText("Iniciar sesión");
        c.gridx = 1;
        c.gridy = 2;
        botonConfirmacion.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(!campoUsuario.getText().isBlank() && !(new String(campoContrasena.getPassword())).isBlank())
                    conectarUsuario(campoUsuario.getText(), new String(campoContrasena.getPassword()));
            }
        });
        getRootPane().setDefaultButton(botonConfirmacion);
        add(botonConfirmacion,c);

        //Cuarta fila: Botón de registro
        botonRegistro = new JButton();
        botonRegistro.setText("Registrarse");
        c.gridx = 1;
        c.gridy = 3;
        botonRegistro.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
                new VentanaRegistro(servidor);
                setVisible(true);
            }
        });
        add(botonRegistro,c);

        getRootPane().registerKeyboardAction(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        
        pack();
        setResizable(false);
        setVisible(true);
    }

    private void conectarUsuario(String userName, String password) {
        CallbackHandler cliente;

        try {
            cliente = new CallbackHandler();
        } catch(RemoteException err) {
            JOptionPane.showMessageDialog(null, 
                "No se pudo crear nuestra referencia remota"+"\t"+err.getMessage());
            return;
        }
        try {
            Cliente.generateNonce();
            servidor.conectarCliente(userName, password, cliente, Cliente.getNonce());

            Cliente.setUsuario(userName);
            cliente.setVentanaPrincipal(new VentanaPrincipal(servidor, cliente));
            this.dispose();
        }  catch(RemoteException | ServerException err){
            JOptionPane.showMessageDialog(null,
                "Fallo al comunicarse con el servidor:\n\t"+err.getMessage());
        } catch(AuthException err) {
            JOptionPane.showMessageDialog(null,
                "Error de autenticación:\n\t"+err.getMessage());
        }
        
        return;
        
    }

}
