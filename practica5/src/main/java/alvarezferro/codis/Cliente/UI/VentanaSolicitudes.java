package alvarezferro.codis.Cliente.UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.rmi.RemoteException;

import alvarezferro.codis.API.SignUpHandlerInterface;
import alvarezferro.codis.API.Excepciones.AuthException;
import alvarezferro.codis.API.Excepciones.ForbiddenActionException;
import alvarezferro.codis.API.Excepciones.ServerException;
import alvarezferro.codis.Cliente.Cliente;

public class VentanaSolicitudes extends JFrame {
    SignUpHandlerInterface servidor;
    JTabbedPane pestanas;
    JPanel panel1,panel2;
    JList<String> listaSolicitudes;
    JLabel mensajeInformativo1,mensajeInformativo2;
    JColoredButton botonAceptar,botonRechazar;
    JButton botonEnviar;
    JTextField campoUsuario;

    public VentanaSolicitudes(SignUpHandlerInterface servidor) {
        this.servidor = servidor;

        //Inicializamos las características generales de la ventana
        setTitle("Solicitudes de amistad");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setPreferredSize(new Dimension(600,200));
        getContentPane().setLayout(new BorderLayout());
        //getContentPane().setLayout(new BoxLayout(getContentPane(),BoxLayout.LINE_AXIS));

        //La ventana tendrá dos pestañas: una para gestionar las solicitudes recibidas y otra para enviarlas
        pestanas = new JTabbedPane();

        //Primera pestaña: Solicitudes entrantes
        panel1 = new JPanel();
        panel1.setLayout(new BoxLayout(panel1,BoxLayout.LINE_AXIS));

        //Relleno
        panel1.add(Box.createRigidArea(new Dimension(10, 5)));

        //Primera columna: tabla de solicitudes
        JPanel panelLista = new JPanel();
        panelLista.setLayout(new BorderLayout());
        listaSolicitudes = new JList<>();
        ModeloListaSolicitudes m = new ModeloListaSolicitudes();
        listaSolicitudes.setModel(m);
        listaSolicitudes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ModeloListaSolicitudes m = (ModeloListaSolicitudes) listaSolicitudes.getModel();
                if(listaSolicitudes.getSelectedIndex()!=-1) {
                    mensajeInformativo1.setText("¿Quieres hacerte amigo de "+m.getElementAt(listaSolicitudes.getSelectedIndex())+"?");
                    botonAceptar.setEnabled(true);
                    botonRechazar.setEnabled(true);
                }
            }
        });
        m.setElementos(Cliente.getSolicitudes());
        if(m.getSize()<1) 
            listaSolicitudes.setEnabled(false);
        panelLista.add(listaSolicitudes);
        panel1.add(panelLista);

        //Relleno
        panel1.add(Box.createRigidArea(new Dimension(10, 5)));

        //Segunda columna: aceptación y rechazo
        JPanel panelOperaciones = new JPanel();
        panelOperaciones.setLayout(new BoxLayout(panelOperaciones, BoxLayout.PAGE_AXIS));
        mensajeInformativo1 = new JLabel("Aquí puedes echar un vistazo a tus solicitudes de amistad");
        panelOperaciones.add(mensajeInformativo1);

        panelOperaciones.add(Box.createRigidArea(new Dimension(10, 5)));
        botonAceptar = new JColoredButton("Aceptar",Color.GREEN);
        botonAceptar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                aceptarSolicitud();
            }
        });
        botonAceptar.setEnabled(false);
        panelOperaciones.add(botonAceptar);

        panelOperaciones.add(Box.createRigidArea(new Dimension(10, 5)));
        botonRechazar = new JColoredButton("Rechazar",Color.PINK);
        botonRechazar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                rechazarSolicitud();
            }
        });
        botonRechazar.setEnabled(false);
        panelOperaciones.add(botonRechazar);
        panel1.add(panelOperaciones);

        //Relleno
        panel1.add(Box.createRigidArea(new Dimension(10, 5)));

        pestanas.add("Recibidas",panel1);

        //Segunda pestaña: Enviar solcitudes
        panel2 = new JPanel();
        panel2.setLayout(new BoxLayout(panel2,BoxLayout.PAGE_AXIS));

        //Columna única con un mensaje informativo, un campo y un botón de envío
        panel2.add(Box.createVerticalGlue());

        mensajeInformativo2 = new JLabel("Envía una solicitud de amistad a un usuario cuyo nombre conozcas");
        mensajeInformativo2.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel2.add(mensajeInformativo2);

        panel2.add(Box.createRigidArea(new Dimension(10, 5)));

        campoUsuario = new JTextField(10);
        campoUsuario.setAlignmentX(Component.CENTER_ALIGNMENT);
        campoUsuario.setMaximumSize(campoUsuario.getPreferredSize());
        panel2.add(campoUsuario);

        panel2.add(Box.createRigidArea(new Dimension(10, 5)));

        botonEnviar = new JButton("Enviar");
        botonEnviar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(!campoUsuario.getText().isBlank())
                    enviarSolicitud();
            }
        });
        botonEnviar.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel2.add(botonEnviar);

        panel2.add(Box.createVerticalGlue());

        pestanas.add("Enviadas",panel2);

        add(pestanas);

        getRootPane().registerKeyboardAction(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);

        pack();
        setVisible(true);
    }

    private void aceptarSolicitud() {
        ModeloListaSolicitudes m = (ModeloListaSolicitudes) listaSolicitudes.getModel();
        String solicitante = m.getElementAt(listaSolicitudes.getSelectedIndex());
        try {
            servidor.aceptarSolicitudAmistad(Cliente.getUsuario(),Cliente.getToken(),solicitante);
            m.borrarElemento(listaSolicitudes.getSelectedIndex());
            Cliente.removeSolicitud(solicitante);
            mensajeInformativo1.setText("Ahora "+solicitante+" y tú sois amigos. Podéis empezar ya a conversar!");
        } catch(RemoteException | ServerException err){
            JOptionPane.showMessageDialog(null,
                "Fallo al comunicarse con el servidor:\n\t"+err.getMessage());
        } catch(AuthException err) {
            JOptionPane.showMessageDialog(null,
                "Error de autenticación:\n\t"+err.getMessage());
        } catch(ForbiddenActionException err) {
            JOptionPane.showMessageDialog(null,
                "Acción no permitida:\n\t"+err.getMessage());
        }
    }

    private void rechazarSolicitud() {
        ModeloListaSolicitudes m = (ModeloListaSolicitudes) listaSolicitudes.getModel();
        String solicitante = m.getElementAt(listaSolicitudes.getSelectedIndex());
        try {
            servidor.rechazarSolicitudAmistad(Cliente.getUsuario(),Cliente.getToken(),solicitante);
            m.borrarElemento(listaSolicitudes.getSelectedIndex());
            Cliente.removeSolicitud(solicitante);
            mensajeInformativo1.setText("Has rechazado la solicitud de "+solicitante+"...");
        } catch(RemoteException | ServerException err){
            JOptionPane.showMessageDialog(null,
                "Fallo al comunicarse con el servidor:\n\t"+err.getMessage());
        } catch(AuthException err) {
            JOptionPane.showMessageDialog(null,
                "Error de autenticación:\n\t"+err.getMessage());
        } catch(ForbiddenActionException err) {
            JOptionPane.showMessageDialog(null,
                "Acción no permitida:\n\t"+err.getMessage());
        }
    }

    private void enviarSolicitud() {
        if(campoUsuario.getText().equals(Cliente.getUsuario())) {
            JOptionPane.showMessageDialog(null,
                "No puedes hacerte amigo de ti mismo!");
            return;
        }
        try {
            servidor.enviarSolicitudAmistad(Cliente.getUsuario(),Cliente.getToken(),campoUsuario.getText());
            JOptionPane.showMessageDialog(null,
                "Le has enviado una solicitud de amistad a "+campoUsuario.getText()+". Responderá?");
            campoUsuario.setText("");
        } catch(RemoteException | ServerException err){
            JOptionPane.showMessageDialog(null,
                "Fallo al comunicarse con el servidor:\n\t"+err.getMessage());
        } catch(AuthException err) {
            JOptionPane.showMessageDialog(null,
                "Error de autenticación:\n\t"+err.getMessage());
        } catch(ForbiddenActionException err) {
            JOptionPane.showMessageDialog(null,
                "Acción no permitida:\n\t"+err.getMessage());
        }
    }

}