package alvarezferro.codis.Cliente.UI;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

import java.awt.*;
import java.awt.event.*;
import java.rmi.RemoteException;

import alvarezferro.codis.API.Encriptado;
import alvarezferro.codis.API.Usuario;
import alvarezferro.codis.Cliente.Cliente;

public class VentanaChat extends JFrame {

    VentanaPrincipal ventanaPrincipal;
    Usuario interlocutor;
    
    JTextPane panelMensajesRecibidos;
    JTextField campoMensaje;
    JButton botonEnvio;

    public VentanaChat(VentanaPrincipal ventanaPrincipal, Usuario interlocutor) throws RemoteException {
        this.ventanaPrincipal = ventanaPrincipal;
        this.interlocutor = interlocutor;

        String fullLog = Cliente.getChatLog(interlocutor.getUserName());
        initComponents(fullLog);
        
        pack();
        setVisible(true);
    }

    public VentanaChat(VentanaPrincipal ventanaPrincipal, Usuario interlocutor, StyledDocument contenido) throws RemoteException {
        this.ventanaPrincipal = ventanaPrincipal;
        this.interlocutor = interlocutor;

        String fullLog = Cliente.getChatLog(interlocutor.getUserName());
        initComponents(fullLog);

        panelMensajesRecibidos.setStyledDocument(contenido);

        StyledDocument mensajes = panelMensajesRecibidos.getStyledDocument();
        SimpleAttributeSet izquierda = new SimpleAttributeSet();
        StyleConstants.setAlignment(izquierda, StyleConstants.ALIGN_LEFT);
        mensajes.setParagraphAttributes(panelMensajesRecibidos.getText().length(),fullLog.length(), izquierda, false);
        try {
            mensajes.insertString(mensajes.getLength(),fullLog+"\n",null);
        } catch (BadLocationException err) {
            System.out.println("UPS");
        }
        
        pack();
        setVisible(true);
    }

    private void initComponents(String fullLog) {
        //Se inicializan las características generales de la ventana
        setTitle("Conversación con "+interlocutor.getUserName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setPreferredSize(new Dimension(300,600));
        getContentPane().setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();

        //Configuraciones globales de anchura y espaciado
        c.insets = new Insets(5,10,5,10);
        c.fill=GridBagConstraints.BOTH;
        
        //El panel de mensajes ocupa dos filas y tres columnas
        panelMensajesRecibidos = new JTextPane();
        panelMensajesRecibidos.setEditable(false);
        if(fullLog.equals(""))
            panelMensajesRecibidos.setText(fullLog);
        else
            panelMensajesRecibidos.setText(fullLog+"\n");
        c.gridx = 0;
        c.gridy = 0;
        c.gridheight = 2;
        c.gridwidth = 3;
        c.weightx = 1;
        c.weighty = 1;
        c.anchor = GridBagConstraints.PAGE_START;
        JPanel panel1 = new JPanel();
        panel1.setLayout(new BorderLayout());
        panel1.add(panelMensajesRecibidos);
        add(panel1,c);
        
        //Debajo se encuentran el campo de mensaje y el botón de envío
        c.fill=GridBagConstraints.HORIZONTAL;
        c.anchor=GridBagConstraints.CENTER;
        campoMensaje = new JTextField();
        c.gridx = 0;
        c.gridy = 2;
        c.gridheight = 1;
        c.gridwidth = 2;
        c.weightx = 0.01;
        c.weighty = 0.01;
        add(campoMensaje,c);
        botonEnvio = new JButton();
        botonEnvio.setText("Enviar");
        c.gridx = 2;
        c.gridy = 2;
        c.gridheight = 1;
        c.gridwidth = 1;
        c.weightx = 0;
        botonEnvio.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(!campoMensaje.getText().isBlank())
                    enviarMensaje(campoMensaje.getText());
            }
        });
        getRootPane().setDefaultButton(botonEnvio);
        add(botonEnvio,c);

        getRootPane().registerKeyboardAction(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cerrarVentana();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);

        this.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e ) {
                cerrarVentana();
            }
        });
    }

    public void enviarMensaje(String mensaje) {
        try {
            byte[] mensajeEncriptado = Encriptado.cifrar(mensaje, Cliente.getClave(interlocutor.getUserName()));
            interlocutor.getReferencia().enviarMensaje(Cliente.getUsuario(), mensajeEncriptado);
            StyledDocument mensajes = panelMensajesRecibidos.getStyledDocument();
            SimpleAttributeSet derecha = new SimpleAttributeSet();
            StyleConstants.setAlignment(derecha, StyleConstants.ALIGN_RIGHT);
            mensajes.setParagraphAttributes(panelMensajesRecibidos.getText().length(), mensaje.length(), derecha, false);
            try {
                mensajes.insertString(mensajes.getLength(),mensaje+"\n",null);
            } catch (BadLocationException err) {
                System.out.println("UPS");
            }
            campoMensaje.setText("");
        } catch(RemoteException err) {
            JOptionPane.showMessageDialog(null,
                "No fue posible alcanzar al interlocutor. Intenta enviar de nuevo el mensaje");
        }
    }

    public void recibirMensaje(String mensaje) {
        StyledDocument mensajes = panelMensajesRecibidos.getStyledDocument();
        SimpleAttributeSet izquierda = new SimpleAttributeSet();
        StyleConstants.setAlignment(izquierda, StyleConstants.ALIGN_LEFT);
        mensajes.setParagraphAttributes(panelMensajesRecibidos.getText().length(), mensaje.length(), izquierda, false);
        try {
            mensajes.insertString(mensajes.getLength(),mensaje+"\n",null);
        } catch (BadLocationException err) {
            System.out.println("UPS");
        }
    }

    private void cerrarVentana() {
        ventanaPrincipal.almacenarContenidoChat(interlocutor.getUserName(), panelMensajesRecibidos.getStyledDocument());
        ventanaPrincipal.cerrarChat(interlocutor.getUserName());
        dispose();
    }
    
}
