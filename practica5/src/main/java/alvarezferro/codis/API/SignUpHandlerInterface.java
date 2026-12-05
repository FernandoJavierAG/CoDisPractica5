package alvarezferro.codis.API;

import java.rmi.Remote;
import java.rmi.RemoteException;

import javax.crypto.SecretKey;

import alvarezferro.codis.API.Excepciones.AuthException;
import alvarezferro.codis.API.Excepciones.ForbiddenActionException;
import alvarezferro.codis.API.Excepciones.ServerException;

// Objeto remoto del Servidor, empleado en la comunicación con clientes.
// Todas las funciones deben solicitar autenticación.

// Los valores de retorno son codigos de error, con valores enumerados en la clase CodigosError de este paquete.
public interface SignUpHandlerInterface extends Remote {

    // Función que llama un cliente para crear una cuenta en el servidor.
    public void inscribirUsuario(String userName, String password) 
        throws RemoteException, ServerException, ForbiddenActionException;

    // Funcion que llama un cliente para modificar su contraseña.
    public void modificarContrasena(String userName, String oldPassword, String newPassword) 
        throws RemoteException, ServerException, AuthException;

    // Funcion que llama un cliente para iniciar sesion en el servidor y pasar a estar en linea.
    // Devuelve el token de autenticación a usar entre el servidor y el cliente.
    public void conectarCliente(String userName, String password, CallbackHandlerInterface cliente, SecretKey Nonce) 
        throws RemoteException, ServerException, AuthException;

    // Funcion que llama un cliente para cerrar sesion en el servidor.
    public void cerrarSesion(String userName, SecretKey token) 
        throws RemoteException, ServerException, AuthException;
    
    // Funcion que llama un cliente para enviar una solicitud de amistad al usuario con nombre 'destinatario'.
    public void enviarSolicitudAmistad(String userName, SecretKey token, String destinatario) 
        throws RemoteException, ServerException, AuthException, ForbiddenActionException;

    // Funcion que llama un cliente para aceptar una solicitud de amistad que le envió previamente el usuario 'solicitante'.
    public void aceptarSolicitudAmistad(String userName, SecretKey token, String solicitante) 
        throws RemoteException, ServerException, AuthException, ForbiddenActionException;

    // Funcion que llama un cliente para rechazar la solicitud de amistad entrante que le envió 'solicitante'
    public void rechazarSolicitudAmistad(String userName, SecretKey token, String solicitante) 
        throws RemoteException, ServerException, AuthException, ForbiddenActionException;

    // funcion que llama un cliente para retirar la solicitud de amistad que envió a 'destinatario'
    public void cancelarSolicitudAmistad(String userName, SecretKey token, String destinatario) 
        throws RemoteException, ServerException, AuthException, ForbiddenActionException;

    // Funcion que llama un cliente para romper la relación de amistad con 'amigo'
    public void eliminarAmistad(String userName, SecretKey token, String amigo) 
        throws RemoteException, ServerException, AuthException, ForbiddenActionException;
}
