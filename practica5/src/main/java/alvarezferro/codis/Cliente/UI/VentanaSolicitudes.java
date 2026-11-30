package alvarezferro.codis.Cliente.UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

import alvarezferro.codis.API.SignUpHandlerInterface;

public class VentanaSolicitudes extends JFrame {
    SignUpHandlerInterface servidor;
    JList<String> listaSolicitudes;
    JLabel mensajeInformativo;
    JButton botonAceptar,botonRechazar;

    public VentanaSolicitudes(SignUpHandlerInterface servidor) {
        this.servidor = servidor;

        //Inicializamos las características generales de la ventana
        setTitle("Solicitudes de amistad");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setPreferredSize(new Dimension(600,200));
        getContentPane().setLayout(new BoxLayout(getContentPane(),BoxLayout.LINE_AXIS));

        //Relleno
        add(Box.createRigidArea(new Dimension(10, 5)));

        //Primera columna: tabla de solicitudes
        listaSolicitudes = new JList<>();
        JPanel panelLista = new JPanel();
        panelLista.setLayout(new BorderLayout());
        panelLista.add(listaSolicitudes);
        add(panelLista);

        //Relleno
        add(Box.createRigidArea(new Dimension(10, 5)));

        //Segunda columna: aceptación y rechazo
        JPanel panelOperaciones = new JPanel();
        panelOperaciones.setLayout(new BoxLayout(panelOperaciones, BoxLayout.PAGE_AXIS));
        mensajeInformativo = new JLabel("Aquí puedes echar un vistazo a tus solicitudes de amistad");
        panelOperaciones.add(mensajeInformativo);

        panelOperaciones.add(Box.createRigidArea(new Dimension(10, 5)));
        botonAceptar = new JButton("Aceptar");
        botonAceptar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(null,
                "Si ves esto, todo va bien");
                aceptarSolicitud();
            }
        });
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
        panelOperaciones.add(botonRechazar);
        add(panelOperaciones);

        //Relleno
        add(Box.createRigidArea(new Dimension(10, 5)));

        pack();
        setVisible(true);
    }

    private void aceptarSolicitud() {

    }

    private void rechazarSolicitud() {

    }

}