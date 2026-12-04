package alvarezferro.codis.Cliente.UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;

import alvarezferro.codis.API.CallbackHandlerInterface;
import alvarezferro.codis.API.MessageHandlerInterface;
import alvarezferro.codis.API.SignUpHandlerInterface;
import alvarezferro.codis.API.Excepciones.AuthException;
import alvarezferro.codis.API.Excepciones.ForbiddenActionException;
import alvarezferro.codis.API.Excepciones.ServerException;
import alvarezferro.codis.Cliente.Cliente;

public class VentanaPrincipal extends JFrame {
    SignUpHandlerInterface servidor; CallbackHandlerInterface cliente;

    ArrayList<JButton> amigosEnLinea;

    HashMap<String, VentanaChat> chatsAbiertos;

    JLabel ultimasConexiones,ultimasDesconexiones;
    JButton botonModificarContrasena,botonConsultarSolicitudes;
    //JButton cerrarSesion
    //JButton eliminarAmigo
    int altoVentana,anchoVentana;

    //Nuevo plan de ventana:
    //  --> TabbedPane con pestañas a la derecha y colores dependiendo de si está o no en línea y si tiene mensajes pendientes
    //  --> Integrar VentanaChat dentro de las pestaña
    //  --> Un resumen de actividad más detallado, notificando la llegada de solicitudes de amistad y aceptaciones recientes
    //  --> Personalizar la operación de cierre para cerrar sesión en el servidor antes de salir del programa
    //  --> Si sobra tiempo, quizás un modo oscuro?


    public VentanaPrincipal(SignUpHandlerInterface servidor, CallbackHandlerInterface cliente) {
        this.servidor = servidor;
        this.cliente = cliente;
        Cliente.setVentanaPrincipal(this);

        //Se inicializan las características generales de la ventana
        setTitle("Ventana principal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new GridBagLayout());

        amigosEnLinea = new ArrayList<>();
        for(String amigo : Cliente.getAmigos()) {
            JButton botonInicioChat = new JButton();
            botonInicioChat.setText(amigo);
            botonInicioChat.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    JOptionPane.showMessageDialog(null,
                    "Si ves esto, todo va bien");
                    JButton botonPulsado = (JButton) e.getSource();
                    iniciarChat(botonPulsado.getText());
                }
            });
            amigosEnLinea.add(botonInicioChat);
        }

        chatsAbiertos = new HashMap<>();

        ultimasConexiones = new JLabel();
        ultimasConexiones.setText("Últimos amigos en conectarse: ");
        ultimasDesconexiones = new JLabel();
        ultimasDesconexiones.setText("Últimos amigos en desconectarse: ");

        botonModificarContrasena = new JButton();
        botonModificarContrasena.setText("Modificar contrasena");
        botonModificarContrasena.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new ModificacionContrasena(servidor);
            }
        });

        botonConsultarSolicitudes = new JButton();
        botonConsultarSolicitudes.setText("Consultar solicitudes de amistad");
        botonConsultarSolicitudes.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new VentanaSolicitudes(servidor);
            }
        });

        disponerChats();

        //pestanas.setBackgroundAt(1, Color.PINK);

        pack();
        //setResizable(false);
        setVisible(true);
    }

    public void notificarInicioSesion(String amigo) {
        System.out.println(amigo+" en linea.");
    }

    public void notificarCierreSesion(String amigo) {
        System.out.println(amigo+"ha cerrado sesión.");
    }

    public void mostrarMensaje(String remitente, String mensaje) {
        System.out.println("["+remitente+"] : "+mensaje);
    }

    private void iniciarChat(String interlocutor) {
        try {
            MessageHandlerInterface chat = servidor.iniciarChat(Cliente.getUsuario(), Cliente.getContrasena(), interlocutor);
            chatsAbiertos.put(interlocutor, new VentanaChat(chat,interlocutor));
        } catch (RemoteException | ServerException err) {
            System.out.println("Error al solicitar un chat con "+interlocutor+".\n\t"+err.getMessage());
            return;
        } catch (AuthException err) {
            System.out.println("Error de autenticacion:\n\t"+err.getMessage());
            return;
        } catch (ForbiddenActionException err) {
            System.out.println("Accion no permitida:\n\t"+err.getMessage());
            return;
        }
    }

    public void recibirMensaje(String interlocutor, String mensaje)  {
        VentanaChat ventanaInterlocutor = chatsAbiertos.get(interlocutor);
        if(ventanaInterlocutor != null)
            ventanaInterlocutor.recibirMensaje(mensaje);
    }

    public void addAmigoEnLinea(String amigo) {
        JButton botonInicioChat = new JButton();
        botonInicioChat.setText(amigo);
        botonInicioChat.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    JOptionPane.showMessageDialog(null,
                    "Si ves esto, todo va bien");
                    JButton botonPulsado = (JButton) e.getSource();
                    iniciarChat(botonPulsado.getText());
                }
            });
        amigosEnLinea.add(botonInicioChat);
        disponerChats();
    }

    public void removeAmigoEnLinea(String amigo) {
        for(JButton botonInicioChat : amigosEnLinea) {
            if(botonInicioChat.getText().equals(amigo))
                amigosEnLinea.remove(botonInicioChat);
        }
    }

    public void disponerChats() {
        GridBagConstraints c = new GridBagConstraints();
        
        //Configuraciones globales de anchura y espaciado
        c.insets = new Insets(5,10,5,10);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0;
        c.gridy = 0;
        for(JButton botonInicioChat : amigosEnLinea) {
            add(botonInicioChat, c);
            c.gridy++;
            if(c.gridy == 5) {
                c.gridx++;
                c.gridy = 0;
            }
        }
        altoVentana = c.gridy+3;
        anchoVentana = c.gridx;

        c.fill = GridBagConstraints.NONE;
        c.gridx = 0;

        c.gridy++;
        add(ultimasConexiones,c);
        c.gridy++;
        add(ultimasDesconexiones,c);
        c.gridy++;
        add(botonConsultarSolicitudes,c);
        c.gridx = anchoVentana+1;
        add(botonModificarContrasena,c);

        pack();
    }
}
