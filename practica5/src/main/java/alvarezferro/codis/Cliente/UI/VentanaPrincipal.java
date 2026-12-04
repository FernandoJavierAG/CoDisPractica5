package alvarezferro.codis.Cliente.UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;

import alvarezferro.codis.API.CallbackHandlerInterface;
import alvarezferro.codis.API.SignUpHandlerInterface;
import alvarezferro.codis.API.Excepciones.AuthException;
import alvarezferro.codis.API.Excepciones.ServerException;
import alvarezferro.codis.Cliente.Cliente;

public class VentanaPrincipal extends JFrame {
    SignUpHandlerInterface servidor; CallbackHandlerInterface cliente;

    ArrayList<JButton> amigos;
    ArrayList<String> ultimosConectados,ultimosDesconectados,ultimasRecibidas,ultimasAceptadas;

    HashMap<String, VentanaChat> chatsAbiertos;

    JLabel mensajeInformativo1,ultimasConexiones,ultimasDesconexiones;
    JButton botonModificarContrasena,botonConsultarSolicitudes,botonCerrarSesion,botonEliminarAmistad;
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
        setTitle("Te damos la bienvenida, "+Cliente.getUsuario()+"!");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new GridBagLayout());

        amigos = new ArrayList<>();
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
            amigos.add(botonInicioChat);
        }

        chatsAbiertos = new HashMap<>();
        ultimosConectados = new ArrayList<>();
        ultimosDesconectados = new ArrayList<>();
        ultimasAceptadas = new ArrayList<>();
        ultimasRecibidas = new ArrayList<>();

        mensajeInformativo1 = new JLabel();
        mensajeInformativo1.setText("Amigos en línea: ");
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

        botonCerrarSesion = new JButton();
        botonCerrarSesion.setText("Cerrar sesión");
        botonCerrarSesion.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cerrarSesion();
            }
        });

        botonEliminarAmistad = new JButton();
        botonEliminarAmistad.setText("Eliminar amistades");
        botonEliminarAmistad.addActionListener(new ActionListener() {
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

    public void notificarCierreSesion(String amigo) {
        System.out.println(amigo+"ha cerrado sesión.");
    }

    public void mostrarMensaje(String remitente, String mensaje) {
        System.out.println("["+remitente+"] : "+mensaje);
    }

    private void iniciarChat(String interlocutor) {
        try {
            chatsAbiertos.put(interlocutor, new VentanaChat(Cliente.getAmigo(interlocutor)));
        } catch (RemoteException  err) {
            System.out.println("Error al iniciar un chat con "+interlocutor+".\n\t"+err.getMessage());
            return;
        }
    }

    public void recibirMensaje(String interlocutor, String mensaje)  {
        VentanaChat ventanaInterlocutor = chatsAbiertos.get(interlocutor);

        if(ventanaInterlocutor == null)
            ;// Pendiente - Notificacion si nos envian 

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
        amigos.add(botonInicioChat);
        ultimosConectados.add(amigo);
        if(ultimosConectados.size()>5)
            ultimosConectados.remove(0);
        disponerChats();
    }

    public void removeAmigoEnLinea(String amigo) {
        for(JButton botonInicioChat : amigos) {
            if(botonInicioChat.getText().equals(amigo)){
                amigos.remove(botonInicioChat);
                ultimosDesconectados.add(amigo);
                if(ultimosDesconectados.size()>5)
                    ultimosDesconectados.remove(0);
            }
        }
    }

    public void disponerChats() {
        getContentPane().removeAll();

        GridBagConstraints c = new GridBagConstraints();
        
        //Configuraciones globales de anchura y espaciado
        c.insets = new Insets(5,10,5,10);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0;
        c.gridy = 0;
        add(mensajeInformativo1,c);
        c.gridy++;
        for(JButton botonInicioChat : amigos) {
            add(botonInicioChat, c);
            c.gridy++;
            if(c.gridy == 6) {
                c.gridx++;
                c.gridy = 1;
            }
        }
        altoVentana = c.gridy+3;
        anchoVentana = c.gridx;

        c.fill = GridBagConstraints.NONE;
        c.gridx = 0;

        c.gridy++;
        ultimasConexiones.setText("Últimos amigos en conectarse: "+ultimosConectados);
        add(ultimasConexiones,c);
        c.gridy++;
        ultimasDesconexiones.setText("Últimos amigos en desconectarse: "+ultimosDesconectados);
        add(ultimasDesconexiones,c);
        
        c.gridy++;
        add(botonConsultarSolicitudes,c);
        c.gridx = anchoVentana+1;
        add(botonModificarContrasena,c);
        c.gridy++;
        c.gridx = anchoVentana;
        add(botonEliminarAmistad,c);
        c.gridx = anchoVentana+1;
        add(botonCerrarSesion,c);


        pack();
    }

    public void cerrarSesion() {
        try {
            servidor.cerrarSesion(Cliente.getUsuario(), Cliente.getContrasena());
            System.exit(0);
        } catch(RemoteException | ServerException err){
            JOptionPane.showMessageDialog(null,
                "Fallo al comunicarse con el servidor:\n\t"+err.getMessage());
        } catch(AuthException err) {
            JOptionPane.showMessageDialog(null,
                "Error de autenticación:\n\t"+err.getMessage());
        }
    }
}
