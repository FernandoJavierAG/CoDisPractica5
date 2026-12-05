package alvarezferro.codis.Servidor;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Set;

import javax.crypto.SecretKey;

import alvarezferro.codis.API.CallbackHandlerInterface;
import alvarezferro.codis.API.Encriptado;
import alvarezferro.codis.API.SignUpHandlerInterface;
import alvarezferro.codis.API.Usuario;
import alvarezferro.codis.API.Excepciones.AuthException;
import alvarezferro.codis.API.Excepciones.ForbiddenActionException;
import alvarezferro.codis.API.Excepciones.ServerException;
import alvarezferro.codis.Servidor.BBDD.FachadaBaseDatos;

public class SignUpHandler extends UnicastRemoteObject implements SignUpHandlerInterface {
    private FachadaBaseDatos fbdd;

    public SignUpHandler(FachadaBaseDatos fbdd) throws RemoteException {
        this.fbdd = fbdd;
    }
    
    // Permite a un usuario crear una cuenta en el servidor.
    public void inscribirUsuario(String userName, String password) 
        throws ServerException, ForbiddenActionException
    {
        fbdd.inscribirUsuario(userName, password);
        Servidor.logMessage("Registrado usuario "+ userName +" con contraseña "+password);
    }

    // Permite a un usuario modificar su contraseña.
    public void modificarContrasena(String userName, String oldPassword, String newPassword)
        throws ServerException, AuthException
    {
        Servidor.autenticarUsuario(userName, oldPassword);

        fbdd.modificarContrasena(userName, newPassword);
        Servidor.logMessage("Actualizada la contraseña del usuario "+ userName +" a "+newPassword);
    }

    // Permite a un cliente conectarse a la aplicación y pasar a estar en linea.
    // Ademas de sus credenciales, el cliente debe facilitar su objeto remoto y una clave de un uso, Nonce.
    // Dicha clave se empleará como parte del handshake entre cliente y servidor, para asegurar
    // que la respuesta con el token de sesión proviene efectivamente del servidor.
    public void conectarCliente(String userName, String password, CallbackHandlerInterface cliente, SecretKey Nonce) 
        throws ServerException, AuthException
    {
        Servidor.autenticarUsuario(userName, password);
        Servidor.logMessage("Nuevo inicio de sesión de "+userName);

        Usuario nuevoUsuario = new Usuario(userName, cliente);

        SecretKey token = Encriptado.generarClave();
        try {
            cliente.conectarAcknowledgement(Nonce, token);
        } catch (RemoteException err) {
            Servidor.logMessage("\tError de conexion con el nuevo usuario. Abortando...");
            throw new ServerException("El servidor no pudo comunicarse con el cliente.");
        }

        Servidor.addUsuario(nuevoUsuario, token);

        Set<String> amigos = Servidor.getAmigos(userName);
        try {
            cliente.recibirListaAmigos(new ArrayList<>(amigos));
        } catch (RemoteException err) {
            Servidor.logMessage("Error de conexion con el nuevo usuario. Abortando...");
            throw new ServerException("El servidor no pudo comunicarse con el cliente.");
        }
        for(String amigo : amigos) {
            Usuario usrAmigo = Servidor.getUsuario(amigo);
            
            if(usrAmigo == null) // no está en linea
                continue;

            SecretKey clavePrivada = Encriptado.generarClave();
            try {
                nuevoUsuario.getReferencia().conectarAmigo(Servidor.getToken(nuevoUsuario), usrAmigo, clavePrivada);
            } catch(RemoteException err) {
                Servidor.logMessage("\tError de conexion con el nuevo usuario. Abortando...");
                Servidor.removeUsuario(userName);
                Servidor.notificarCierreSesion(userName);
                throw new ServerException("El servidor no pudo comunicarse con el cliente.");
            }
        
            try {
                usrAmigo.getReferencia().conectarAmigo(Servidor.getToken(usrAmigo), nuevoUsuario, clavePrivada);
            } catch (RemoteException err) {
                Servidor.logMessage("\tError al conectar con el amigo "+ amigo+".");
                continue;
            }
        }

        Servidor.notificarSolicitudesPendientes(nuevoUsuario);  
    }

    // Permite a un cliente cerrar su sesión actual.
    public void cerrarSesion(String userName, SecretKey token) 
        throws ServerException, AuthException
    {
        Servidor.checkToken(userName, token);

        Servidor.notificarCierreSesion(userName);
        Servidor.removeUsuario(userName);
    }

    // Permite enviar una solicitud de amistad a otro usuario.
    public void enviarSolicitudAmistad(String userName, SecretKey token, String destinatario) 
        throws ServerException, AuthException, ForbiddenActionException
    {
        Servidor.checkToken(userName, token);

        Servidor.logMessage("Registrando solicitud de amistad de "+userName+" a "+destinatario);

        Usuario usrDestinatario = Servidor.getUsuario(destinatario);

        if(usrDestinatario != null) { // Esta en linea en este momento.
            try {
                usrDestinatario.getReferencia().notificarSolicitudAmistad(Servidor.getToken(usrDestinatario),userName);
            } catch(RemoteException err) {
                Servidor.logMessage("\tNo se ha podido notificar la solicitud:\n\t\t"+err.getMessage());
            } // La ignoramos. Ya sera notificado la proxima vez que inicie sesión.
        }         

        fbdd.enviarSolicitudAmistad(userName, destinatario);
    }

    // Permite aceptar una solicitud de amistad de otro usuario.
    public void aceptarSolicitudAmistad(String userName, SecretKey token, String solicitante) 
        throws ServerException, AuthException, ForbiddenActionException
    {
        Servidor.checkToken(userName, token);

        Servidor.logMessage("Registrando aceptacion de amistad de "+solicitante+" a "+userName);
        
        fbdd.aceptarSolicitudAmistad(userName, solicitante);

        Usuario usrSolicitante = Servidor.getUsuario(solicitante);
        Usuario usrDestinatario = Servidor.getUsuario(userName);
        if(usrSolicitante != null) {
            try {
                usrSolicitante.getReferencia().notificarSolicitudAceptada(Servidor.getToken(usrSolicitante), userName);
            } catch(RemoteException err) {
                Servidor.logMessage("\tNo se ha podido notificar la aceptacion:\n\t\t"+err.getMessage());
            }
        }

        if(usrSolicitante != null && usrDestinatario != null) { // Ambos en linea.
            SecretKey clavePrivada = Encriptado.generarClave();
            try {
                usrSolicitante.getReferencia().conectarAmigo(Servidor.getToken(usrSolicitante), usrDestinatario, clavePrivada);
                usrDestinatario.getReferencia().conectarAmigo(Servidor.getToken(usrDestinatario),usrSolicitante, clavePrivada);
            } catch(RemoteException err) {}        
        }
    }

    // Permite rechazar una solicitud de amistad de otro usuario.
    public void rechazarSolicitudAmistad(String userName, SecretKey token, String solicitante) 
        throws ServerException, AuthException, ForbiddenActionException
    {
        Servidor.checkToken(userName, token);

        fbdd.eliminarSolicitudAmistad(solicitante, userName);
        Servidor.logMessage("Eliminada solicitud de amistad de "+solicitante+" a "+userName+" por rechazo de "+userName);
    }

    // Permite cancelar una solicitud de amistad enviada previamente
    public void cancelarSolicitudAmistad(String userName, SecretKey token, String destinatario) 
        throws ServerException, AuthException, ForbiddenActionException
    {
        Servidor.checkToken(userName, token);
        
        fbdd.eliminarSolicitudAmistad(userName, destinatario);
        Servidor.logMessage("Eliminada solicitud de amistad de "+userName+" a "+destinatario+" por rechazo de "+userName);
    }

    // Permite romper una solicitud de amistad.
    public void eliminarAmistad(String userName, SecretKey token, String amigo) 
        throws ServerException, AuthException, ForbiddenActionException
    {
        Servidor.checkToken(userName, token);
        
        fbdd.eliminarAmistad(userName, amigo);

        Usuario usrSolicitante = Servidor.getUsuario(amigo);
        Usuario usrAmigo = Servidor.getUsuario(userName);

        try {
        if(usrSolicitante != null)
            usrSolicitante.getReferencia().notificarCierreSesion(Servidor.getToken(usrSolicitante), usrAmigo.getUserName());
        if(usrAmigo != null)
            usrAmigo.getReferencia().notificarCierreSesion(Servidor.getToken(usrAmigo), usrSolicitante.getUserName());
        } catch(RemoteException err) {}       

        Servidor.logMessage("Eliminada amistad entre "+userName+" y "+amigo+" por rechazo de "+userName);
    }
}
