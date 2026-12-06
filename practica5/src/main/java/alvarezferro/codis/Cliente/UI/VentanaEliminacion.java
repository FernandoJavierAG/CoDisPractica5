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

public class VentanaEliminacion extends JFrame {

    SignUpHandlerInterface servidor;
    JList<String> listaAmigos;
    JLabel mensajeInformativo;
    JColoredButton botonEliminar;


    public VentanaEliminacion(SignUpHandlerInterface servidor) {
        this.servidor = servidor;

        //Inicializamos las características generales de la ventana
        setTitle("Eliminar amistades");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setPreferredSize(new Dimension(500,200));
        getContentPane().setLayout(new BorderLayout());

        getContentPane().setLayout(new BoxLayout(getContentPane(), BoxLayout.LINE_AXIS));

        //Relleno
        add(Box.createRigidArea(new Dimension(10, 5)));

        //Primera columna: lista de amistades
        JPanel panelLista = new JPanel();
        panelLista.setLayout(new BorderLayout());
        listaAmigos = new JList<>();
        ModeloListaSolicitudes m = new ModeloListaSolicitudes();
        listaAmigos.setModel(m);
        listaAmigos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ModeloListaSolicitudes m = (ModeloListaSolicitudes) listaAmigos.getModel();
                if(listaAmigos.getSelectedIndex() != -1) {
                    mensajeInformativo.setText("¿Quieres romper tu amistad con "+m.getElementAt(listaAmigos.getSelectedIndex())+"?");
                    botonEliminar.setEnabled(true);
                }
            }
        });
        cargarListaAmigos();
        panelLista.add(listaAmigos);
        add(panelLista);

        //Relleno
        add(Box.createRigidArea(new Dimension(10,5)));

        //Segunda columna: mensaje y botón de eliminación
        JPanel panelEliminacion = new JPanel();
        panelEliminacion.setLayout(new BoxLayout(panelEliminacion, BoxLayout.PAGE_AXIS));
        mensajeInformativo = new JLabel("Aquí puedes eliminar a alguna de tus amistades");
        panelEliminacion.add(mensajeInformativo);
        botonEliminar = new JColoredButton("Eliminar",Color.PINK);
        botonEliminar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                eliminarAmistad();
            }
        });
        botonEliminar.setEnabled(false);
        panelEliminacion.add(botonEliminar);
        add(panelEliminacion);

        //Relleno
        add(Box.createRigidArea(new Dimension(10,5)));

        getRootPane().registerKeyboardAction(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);

        pack();
        setVisible(true);
    }

    private void eliminarAmistad() {
        ModeloListaSolicitudes m = (ModeloListaSolicitudes) listaAmigos.getModel();
        String amigo = m.getElementAt(listaAmigos.getSelectedIndex());
        try {
            if(JOptionPane.showConfirmDialog(null, "¿Seguro que quieres eliminar a "+amigo+"?","Confirmación", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                servidor.eliminarAmistad(Cliente.getUsuario(), Cliente.getToken(), amigo);
                cargarListaAmigos();
                mensajeInformativo.setText("Has roto tu amistad con "+amigo+"...");
            }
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

    private void cargarListaAmigos() {
        ModeloListaSolicitudes modelo = (ModeloListaSolicitudes) listaAmigos.getModel();
        modelo.setElementos(new ArrayList<>(Cliente.getListaAmigos()));
    }
    
}
