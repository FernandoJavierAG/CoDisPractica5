package alvarezferro.codis.API;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;

import javax.crypto.SecretKey;

// Objeto remoto del cliente, empleado para la interacción con el Servidor.
public interface CallbackHandlerInterface extends Remote {

    // Funcion llamada por el Servidor cada vez que un amigo pasa a estar offline.
    public void notificarCierreSesion(String usuario) throws RemoteException;

    // Funcion llamada por el Servidor cuando 'usuario' le envia una solicitud de amistad.
    public void notificarSolicitudAmistad(String usuario) throws RemoteException;

    // Funcion llamada por el Servidor cuando 'destinatario' acepta una solicitud de amistade que le envió previamente.
    public void notificarSolicitudAceptada(String destinatario) throws RemoteException;

    //Función llamada por el Servidor en el momento de la conexión de un cliente para enviarle su lista de amigos
    public void recibirListaAmigos(ArrayList<String> amigos) throws RemoteException;

    // Funcion que comunica a un cliente las referencias remotas de un amigo.
    public void conectarAmigo(Usuario amigo, SecretKey clave) throws RemoteException;

    // Funcion llamada por el usuario 'remitente' para enviar un mensaje al cliente.
    public void enviarMensaje(String remitente, byte[] mensajeEncriptado) throws RemoteException;

}
