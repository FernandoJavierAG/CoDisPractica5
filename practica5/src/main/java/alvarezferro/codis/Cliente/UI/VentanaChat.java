package alvarezferro.codis.Cliente.UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.rmi.RemoteException;

import alvarezferro.codis.API.MessageHandlerInterface;

public class VentanaChat extends JFrame {
    MessageHandlerInterface interlocutor;
    JTextPane panelMensajesRecibidos;
    JTextField campoMensaje;
    JButton botonEnvio;

    public VentanaChat(MessageHandlerInterface interlocutor) {
        this.interlocutor = interlocutor;

        //Se inicializan las características generales de la ventana
        setTitle("Conversación con "+interlocutor);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();

        //Configuraciones globales de anchura y espaciado
        c.insets = new Insets(5,10,5,10);
        c.fill=GridBagConstraints.HORIZONTAL;

        //El panel de mensajes ocupa dos filas y tres columnas
        panelMensajesRecibidos = new JTextPane();
        c.gridx = 0;
        c.gridy = 0;
        c.gridheight = 2;
        c.gridwidth = 3;
        add(panelMensajesRecibidos,c);

        //Debajo se encuentran el campo de mensaje y el botón de envío
        campoMensaje = new JTextField();
        c.gridx = 0;
        c.gridy = 4;
        c.gridheight = 1;
        c.gridwidth = 2;
        add(campoMensaje,c);
        botonEnvio = new JButton();
        c.gridx = 3;
        c.gridy = 4;
        c.gridheight = 1;
        c.gridwidth = 1;
        botonEnvio.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(null,
                "Si ves esto, todo va bien");
                enviarMensaje(campoMensaje.getText());
            }
        });

        pack();
        setResizable(false);
        setVisible(true);
    }

    public void enviarMensaje(String mensaje) {
        try {
            interlocutor.enviarMensaje(mensaje);
            campoMensaje.setText("");
        } catch(RemoteException err) {
            JOptionPane.showMessageDialog(null,
                "No fue posible alcanzar al interlocutor. Intenta enviar de neuvo el mensaje");
        }
    }

    public void recibirMensaje(String interlocutor, String mensaje) {
        System.out.println("Ventana: ["+interlocutor+"]:"+mensaje);
        panelMensajesRecibidos.setText(panelMensajesRecibidos.getText()+mensaje+"\n");
    }
    
}
