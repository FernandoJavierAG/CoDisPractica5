package alvarezferro.codis.Cliente;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Set;

import javax.crypto.SecretKey;
import javax.swing.JOptionPane;

import alvarezferro.codis.API.CallbackHandlerInterface;
import alvarezferro.codis.API.Usuario;
import alvarezferro.codis.API.Excepciones.AuthException;
import alvarezferro.codis.Cliente.UI.VentanaPrincipal;

public class CallbackHandler extends UnicastRemoteObject implements CallbackHandlerInterface {
    VentanaPrincipal ventanaPrincipal;

    public void setVentanaPrincipal(VentanaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
    }

    public CallbackHandler() throws RemoteException {
        
    }

    public void conectarAcknowledgement(SecretKey Nonce, SecretKey token) {
        if(Cliente.getToken()!= null)
            return;
        
        if(Cliente.getNonce().equals(Nonce))
            Cliente.setToken(token);
    }

    public void notificarCierreSesion(SecretKey token, String usuario) {
        try {
            Cliente.checkToken(token);
        } catch (AuthException err) {
            JOptionPane.showMessageDialog(ventanaPrincipal, err.getMessage());
            return;
        }

        Cliente.removeAmigo(usuario);
        ventanaPrincipal.removeAmigoEnLinea(usuario);
        ventanaPrincipal.disponerChats();

        //ventanaPrincipal.notificarCierreSesion(usuario);
    }

    public void notificarSolicitudAmistad(SecretKey token, String usuario) {
        try {
            Cliente.checkToken(token);
        } catch (AuthException err) {
            JOptionPane.showMessageDialog(ventanaPrincipal, err.getMessage());
            return;
        }

        Cliente.addSolicitud(usuario);
    }

    public void notificarSolicitudAceptada(SecretKey token, String destinatario) {
        try {
            Cliente.checkToken(token);
        } catch (AuthException err) {
            JOptionPane.showMessageDialog(ventanaPrincipal, err.getMessage());
            return;
        }

    }

    public void conectarAmigo(SecretKey token, Usuario amigo, SecretKey clave) {
        try {
            Cliente.checkToken(token);
        } catch (AuthException err) {
            JOptionPane.showMessageDialog(ventanaPrincipal, err.getMessage()+"Hola");
            return;
        }
        
        Cliente.addAmigo(amigo, clave);

        if(ventanaPrincipal != null) {
            ventanaPrincipal.addAmigoEnLinea(amigo.getUserName());
            ventanaPrincipal.disponerChats();
        }
    }

    public void enviarMensaje(String remitente, byte[] mensajeEncriptado) {
        Cliente.recibirMensaje(remitente, mensajeEncriptado);
    }

}
