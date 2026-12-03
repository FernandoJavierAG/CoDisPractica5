package alvarezferro.codis.Cliente.UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.rmi.RemoteException;
import java.util.ArrayList;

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
    JButton botonAceptar,botonRechazar,botonEnviar;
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
                mensajeInformativo1.setText("¿Quieres hacerte amigo de "+m.getElementAt(listaSolicitudes.getSelectedIndex())+"?");
                botonAceptar.setEnabled(true);
                botonRechazar.setEnabled(true);
            }
        });
        //ArrayList<String> prueba = new ArrayList<>();
        //prueba.add("Amigo1"); prueba.add("Amigo2");
        //m.setElementos(prueba);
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
        botonAceptar = new JButton("Aceptar");
        botonAceptar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(null,
                "Si ves esto, todo va bien");
                aceptarSolicitud();
            }
        });
        botonAceptar.setEnabled(false);
        panelOperaciones.add(botonAceptar);

        panelOperaciones.add(Box.createRigidArea(new Dimension(10, 5)));
        botonRechazar = new JButton("Rechazar");
        botonRechazar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(null,
                "Si ves esto, todo va bien");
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
                JOptionPane.showMessageDialog(null,
                "Si ves esto, todo va bien");
                enviarSolicitud();
            }
        });
        botonEnviar.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel2.add(botonEnviar);

        panel2.add(Box.createVerticalGlue());

        pestanas.add("Enviadas",panel2);

        //pestanas.setBackgroundAt(1, Color.PINK);

        add(pestanas);

        pack();
        setVisible(true);
    }

    private void aceptarSolicitud() {
        ModeloListaSolicitudes m = (ModeloListaSolicitudes) listaSolicitudes.getModel();
        String solicitante = m.getElementAt(listaSolicitudes.getSelectedIndex());
        try {
            servidor.aceptarSolicitudAmistad(Cliente.getUsuario(),Cliente.getContrasena(),solicitante);
            m.borrarElemento(listaSolicitudes.getSelectedIndex());
            Cliente.removeSolicitud(solicitante);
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
        /*ModeloListaSolicitudes m = (ModeloListaSolicitudes) listaSolicitudes.getModel();
        String solicitante = m.getElementAt(listaSolicitudes.getSelectedIndex());
        try {
            servidor.rechazarSolicitudAmistad(Cliente.getUsuario(),Cliente.getContrasena(),solicitante);
            m.borrarElemento(listaSolicitudes.getSelectedIndex());
            Cliente.removeSolicitud(solicitante);
        } catch(RemoteException | ServerException err){
            JOptionPane.showMessageDialog(null,
                "Fallo al comunicarse con el servidor:\n\t"+err.getMessage());
        } catch(AuthException err) {
            JOptionPane.showMessageDialog(null,
                "Error de autenticación:\n\t"+err.getMessage());
        } catch(ForbiddenActionException err) {
            JOptionPane.showMessageDialog(null,
                "Acción no permitida:\n\t"+err.getMessage());
        }*/
    }

    private void enviarSolicitud() {
        try {
            servidor.enviarSolicitudAmistad(Cliente.getUsuario(),Cliente.getContrasena(),campoUsuario.getText());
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