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

    // Permite al servidor completar el handshake de inicio de sesión.
    // Se comprueba Nonce contra el valor generado al principio del inicio de sesión
    // y se registra el token de sesión que devuelve el servidor.
    public void conectarAcknowledgement(SecretKey Nonce, SecretKey token) {
        if(Cliente.getToken()!= null)
            return;
        
        if(Cliente.getNonce().equals(Nonce))
            Cliente.setToken(token);
    }

    // Permite al servidor comunicar los referencias remotas de un amigo del cliente.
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

    // Permite al servidor notificar el cierre de sesión de un amigo.
    public void notificarCierreSesion(SecretKey token, String usuario) {
        try {
            Cliente.checkToken(token);
        } catch (AuthException err) {
            JOptionPane.showMessageDialog(ventanaPrincipal, err.getMessage());
            return;
        }

        Cliente.removeAmigo(usuario);
        if(ventanaPrincipal != null) {
            ventanaPrincipal.removeAmigoEnLinea(usuario);
            ventanaPrincipal.disponerChats();
        }
    }

    // Permite al servidor notificar la entrada de una solicitud de amistad de otro usuario.
    public void notificarSolicitudAmistad(SecretKey token, String usuario) {
        try {
            Cliente.checkToken(token);
        } catch (AuthException err) {
            JOptionPane.showMessageDialog(ventanaPrincipal, err.getMessage());
            return;
        }

        Cliente.addSolicitud(usuario);
    }

    // Permite al Servidor comunicarle al cliente su lista total de amigos, en linea o no.
    public void enviarListaAmigos(SecretKey token, Set<String> amigos) {
        try {
            Cliente.checkToken(token);
        } catch (AuthException err) {
            JOptionPane.showMessageDialog(ventanaPrincipal, err.getMessage());
            return;
        }

        Cliente.setListaAmigos(amigos);
    }

    // Permite al servidor notificar la ruptura de una amistad.
    public void notificarRupturaAmistad(SecretKey token, String exAmigo) {
        try {
            Cliente.checkToken(token);
        } catch (AuthException err) {
            JOptionPane.showMessageDialog(ventanaPrincipal, err.getMessage());
            return;
        }

        Cliente.eliminarAmistad(exAmigo);
        ventanaPrincipal.removeAmigoEnLinea(exAmigo);
        ventanaPrincipal.descartarContenidoChat(exAmigo);
        Cliente.getChatLog(exAmigo);
        ventanaPrincipal.disponerChats();
    }

    // Permite al servidor notificar que una solicitud de amistad enviada previamente ha sido aceptada.
    public void notificarSolicitudAceptada(SecretKey token, String destinatario) {
        try {
            Cliente.checkToken(token);
        } catch (AuthException err) {
            JOptionPane.showMessageDialog(ventanaPrincipal, err.getMessage());
            return;
        }

    }

    // Permite a otro cliente, de nombre 'remitente', enviar un mensaje encriptadp.
    public void enviarMensaje(String remitente, byte[] mensajeEncriptado) {
        Cliente.recibirMensaje(remitente, mensajeEncriptado);
    }

}
