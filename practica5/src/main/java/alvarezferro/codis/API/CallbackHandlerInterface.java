package alvarezferro.codis.API;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Set;

import javax.crypto.SecretKey;

// Objeto remoto del cliente, empleado para la interacción con el Servidor y otros Clientes.
// Aquellas llamdas que provengan del servidor deberán estar acompañadas de un token que
// verifique su identidad.
public interface CallbackHandlerInterface extends Remote {

    // Función llamada por el Servidor para completar el inicio de sesión.
    // Nonce es el valor enviado por el cliente en su llamada, para verificar la identidad del servidor.
    // token es el token de autenticación que usarán ambos una vez que se inicia la sesion
    public void conectarAcknowledgement(SecretKey Nonce, SecretKey token) throws RemoteException;

    // Funcion  llamada por el Servidor que comunica a un cliente la referencia remota de un amigo.
    public void conectarAmigo(SecretKey token, Usuario amigo, SecretKey clave) throws RemoteException;

    // Funcion llamada por el Servidor cada vez que un amigo, 'usuario', pasa a estar offline.
    public void notificarCierreSesion(SecretKey token, String usuario) throws RemoteException;

    // Funcion llamada por el Servidor cuando 'usuario' le envia una solicitud de amistad al cliente.
    public void notificarSolicitudAmistad(SecretKey token, String usuario) throws RemoteException;

    //Función llamada por el Servidor en el momento de la conexión de un cliente para enviarle su lista de amigos, tanto en linea como offline.
    public void enviarListaAmigos(SecretKey token, Set<String> amigos) throws RemoteException;

    // Funcion llamada por el Servidor para notificar la ruptura de una amistad entre dos usuarios.
    public void notificarRupturaAmistad(SecretKey token, String exAmigo) throws RemoteException; 

    // Funcion llamada por el Servidor cuando 'destinatario' acepta una solicitud de amistade que le envió previamente el cliente.
    public void notificarSolicitudAceptada(SecretKey token, String destinatario) throws RemoteException;

    // Funcion llamada por el usuario 'remitente' para enviar un mensaje al cliente.
    public void enviarMensaje(String remitente, byte[] mensajeEncriptado) throws RemoteException;

}
