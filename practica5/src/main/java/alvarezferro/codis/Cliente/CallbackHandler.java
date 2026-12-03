package alvarezferro.codis.Cliente;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Set;

import alvarezferro.codis.API.CallbackHandlerInterface;
import alvarezferro.codis.API.MessageHandlerInterface;
import alvarezferro.codis.API.Usuario;
import alvarezferro.codis.Cliente.UI.VentanaPrincipal;

public class CallbackHandler extends UnicastRemoteObject implements CallbackHandlerInterface {
    VentanaPrincipal ventanaPrincipal;

    public void setVentanaPrincipal(VentanaPrincipal ventanaPrincipal) {
        this.ventanaPrincipal = ventanaPrincipal;
    }

    public CallbackHandler() throws RemoteException {
        
    }

    public void notificarInicioSesion(Usuario usuario) {
        Cliente.addAmigo(usuario);
        ventanaPrincipal.addAmigoEnLinea(usuario.getUserName());
        ventanaPrincipal.disponerChats();
        
        //ventanaPrincipal.notificarInicioSesion(usuario.getUserName());   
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

    public void conectarAmigos(Usuario amigo) {
        Cliente.addAmigo(amigo);
    }

    public void conectarAmigos(Set<Usuario> amigos) {
        for(Usuario amigo : amigos)
            Cliente.addAmigo(amigo);
    }


    public MessageHandlerInterface iniciarChat(String interlocutor) throws RemoteException {
        Cliente.iniciarChat(interlocutor);

        return new MessageHandler(interlocutor);
    }

}
