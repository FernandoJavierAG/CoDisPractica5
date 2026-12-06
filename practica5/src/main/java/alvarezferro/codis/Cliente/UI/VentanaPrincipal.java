package alvarezferro.codis.Cliente.UI;

import javax.swing.*;
import javax.swing.text.StyledDocument;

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

    ArrayList<JColoredButton> amigosEnLinea;
    ArrayList<String> ultimosConectados,ultimosDesconectados,ultimasRecibidas,ultimasAceptadas;

    HashMap<String, VentanaChat> chatsAbiertos;
    HashMap<String, StyledDocument> contenidoChatsAbiertos;

    JLabel mensajeInformativo1,mensajeInformativo2,ultimasConexiones,ultimasDesconexiones;
    JButton botonModificarContrasena,botonConsultarSolicitudes,botonCerrarSesion,botonEliminarAmistad;
    int altoVentana,anchoVentana;

    //Personalizar la operación de cerrado es lo más importante. También hay que eliminar las ventanas cerradas del chatsAbiertos

    public VentanaPrincipal(SignUpHandlerInterface servidor, CallbackHandlerInterface cliente) {
        this.servidor = servidor;
        this.cliente = cliente;
        Cliente.setVentanaPrincipal(this);

        //Se inicializan las características generales de la ventana
        setTitle("Te damos la bienvenida, "+Cliente.getUsuario()+"!");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new GridBagLayout());

        amigosEnLinea = new ArrayList<>();
        for(String amigo : Cliente.getAmigos()) {
            JColoredButton botonInicioChat = new JColoredButton();
            botonInicioChat.setText(amigo);
            botonInicioChat.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    JColoredButton botonPulsado = (JColoredButton) e.getSource();
                    iniciarChat(botonPulsado.getText());
                }
            });
            amigosEnLinea.add(botonInicioChat);
        }

        chatsAbiertos = new HashMap<>();
        contenidoChatsAbiertos = new HashMap<>();
        ultimosConectados = new ArrayList<>();
        ultimosDesconectados = new ArrayList<>();
        ultimasAceptadas = new ArrayList<>();
        ultimasRecibidas = new ArrayList<>();

        mensajeInformativo1 = new JLabel();
        mensajeInformativo1.setText("Amigos en línea: ");
        mensajeInformativo2 = new JLabel();
        mensajeInformativo2.setText("Amigos desconectados: ");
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
                new VentanaEliminacion(servidor);
            }
        });

        getRootPane().registerKeyboardAction(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cerrarSesion();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                cerrarSesion();
            }
        });

        disponerChats();

        pack();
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
            if(chatsAbiertos.get(interlocutor) == null) {
                if(contenidoChatsAbiertos.get(interlocutor) == null)
                    chatsAbiertos.put(interlocutor, new VentanaChat(this,Cliente.getAmigo(interlocutor)));
                else
                    chatsAbiertos.put(interlocutor, new VentanaChat(this,Cliente.getAmigo(interlocutor),contenidoChatsAbiertos.get(interlocutor)));
            }
            else
                chatsAbiertos.get(interlocutor).setVisible(true);
            for(JColoredButton botonInicioChat : amigosEnLinea) {
                if(botonInicioChat.getText().equals(interlocutor)){
                    botonInicioChat.changeColor(Color.CYAN);
                }
            }
        } catch (RemoteException  err) {
            System.out.println("Error al iniciar un chat con "+interlocutor+".\n\t"+err.getMessage());
            return;
        }
    }

    protected void cerrarChat(String interlocutor) {
        chatsAbiertos.remove(interlocutor);
    }

    public boolean hayChatActivo(String interlocutor) {
        return chatsAbiertos.get(interlocutor) != null;
    }

    public void recibirMensaje(String interlocutor, String mensaje)  {
        VentanaChat ventanaInterlocutor = chatsAbiertos.get(interlocutor);

        if(ventanaInterlocutor == null) {
            for(JColoredButton botonInicioChat : amigosEnLinea) {
                if(botonInicioChat.getText().equals(interlocutor)){
                    botonInicioChat.changeColor(Color.YELLOW);
                }
            }
        }
            

        if(ventanaInterlocutor != null)
            ventanaInterlocutor.recibirMensaje(mensaje);
    }

    public void addAmigoEnLinea(String amigo) {
        JColoredButton botonInicioChat = new JColoredButton();
        botonInicioChat.setText(amigo);
        botonInicioChat.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    JButton botonPulsado = (JButton) e.getSource();
                    iniciarChat(botonPulsado.getText());
                }
            });
        amigosEnLinea.add(botonInicioChat);
        if(ultimosConectados.contains(amigo))
            ultimosConectados.remove(amigo);
        ultimosConectados.add(amigo);
        if(ultimosConectados.size()>5)
            ultimosConectados.remove(0);
        
    }

    public void removeAmigoEnLinea(String amigo) {
        if(chatsAbiertos.get(amigo) != null)
            chatsAbiertos.get(amigo).dispose();
        ArrayList<JColoredButton> eliminados = new ArrayList<>();
        for(JColoredButton botonInicioChat : amigosEnLinea) {
            if(botonInicioChat.getText().equals(amigo)){
                eliminados.add(botonInicioChat);
                if(ultimosDesconectados.contains(amigo))
                    ultimosDesconectados.remove(amigo);
                ultimosDesconectados.add(amigo);
                if(ultimosDesconectados.size()>5)
                    ultimosDesconectados.remove(0);
            }
        }
        amigosEnLinea.removeAll(eliminados);
    }

    public void almacenarContenidoChat(String amigo, StyledDocument contenido) {
        contenidoChatsAbiertos.put(amigo,contenido);
    }

    public void descartarContenidoChat(String amigo) {
        contenidoChatsAbiertos.remove(amigo);
    }

    public void disponerChats() {
        getContentPane().removeAll();

        GridBagConstraints c = new GridBagConstraints();

        ArrayList<String> nombresAmigos = new ArrayList<>();
        
        //Configuraciones globales de anchura y espaciado
        c.insets = new Insets(5,10,5,10);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0;
        c.gridy = 0;
        add(mensajeInformativo1,c);
        c.gridy++;
        for(JColoredButton botonInicioChat : amigosEnLinea) {
            nombresAmigos.add(botonInicioChat.getText());
            add(botonInicioChat, c);
            c.gridy++;
            if(c.gridy == 6) {
                c.gridx++;
                c.gridy = 1;
            }
        }
        altoVentana = c.gridy+1;
        anchoVentana = c.gridx;

        c.gridx = 0;
        c.gridy++;
        add(mensajeInformativo2,c);
        c.gridy++;
        for(String amigo : Cliente.getListaAmigos()) {
            if(!nombresAmigos.contains(amigo)){
                JButton botonDecorativo = new JButton(amigo);
                botonDecorativo.setEnabled(false);
                add(botonDecorativo,c);
                c.gridy++;
                if(c.gridy == altoVentana+6) {
                    c.gridx++;
                    c.gridy = altoVentana+1;
                }
            }
        }
        if(anchoVentana<c.gridx)
            anchoVentana = c.gridx;
        altoVentana = c.gridy+4;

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
        boolean falloYaMostrado = false;
        for(int i=0;i<5;i++) {
            try {
                servidor.cerrarSesion(Cliente.getUsuario(), Cliente.getToken());
                System.exit(0);
            } catch(RemoteException | ServerException err){
                if(!falloYaMostrado)
                    JOptionPane.showMessageDialog(null,
                        "Fallo al comunicarse con el servidor:\n\t"+err.getMessage());
                falloYaMostrado = true;
            } catch(AuthException err) {
                if(!falloYaMostrado)
                    JOptionPane.showMessageDialog(null,
                        "Error de autenticación:\n\t"+err.getMessage());
                falloYaMostrado = true;
            }
        }
        JOptionPane.showMessageDialog(null,
            "Parece que no se pudo alcanzar al servidor. Saliendo sin cerrar sesión...");
        System.exit(0);
    }
}
