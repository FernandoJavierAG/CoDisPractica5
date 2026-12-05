package alvarezferro.codis.Cliente;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;

import javax.crypto.SecretKey;

import alvarezferro.codis.API.CallbackHandlerInterface;
import alvarezferro.codis.API.Usuario;
import alvarezferro.codis.Cliente.UI.VentanaPrincipal;

public class CallbackHandler extends UnicastRemoteObject implements CallbackHandlerInterface {
    VentanaPrincipal ventanaPrincipal;

    public void setVentanaPrincipal(VentanaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
    }

    public CallbackHandler() throws RemoteException {
        
    }

    public void notificarCierreSesion(String usuario) {
        Cliente.removeAmigo(usuario);
        ventanaPrincipal.removeAmigoEnLinea(usuario);
        ventanaPrincipal.disponerChats();

        //ventanaPrincipal.notificarCierreSesion(usuario);
    }

    public void notificarSolicitudAmistad(String usuario) {
        Cliente.addSolicitud(usuario);
    }

    public void notificarSolicitudAceptada(String destinatario) {

    }

    public void conectarAmigo(Usuario amigo, SecretKey clave) {
        Cliente.addAmigo(amigo, clave);

        if(ventanaPrincipal != null) {
            ventanaPrincipal.addAmigoEnLinea(amigo.getUserName());
            ventanaPrincipal.disponerChats();
        }
    }

    public void recibirListaAmigos(ArrayList<String> amigos) {
        Cliente.setListaAmigos(amigos);
    }

    public void enviarMensaje(String remitente, byte[] mensajeEncriptado) {
        Cliente.recibirMensaje(remitente, mensajeEncriptado);
    }

}
