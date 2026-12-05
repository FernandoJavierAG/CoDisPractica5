package alvarezferro.codis.Servidor;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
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

    protected void autenticarUsuario(String userName, String password) 
        throws ServerException, AuthException 
    {
        Servidor.logMessage("Autenticando usuario "+ userName +" con contraseña "+password);

        fbdd.autenticarUsuario(userName, password);
    }

    protected Set<String> getAmigos(String usuario) 
        throws ServerException 
    {
        return fbdd.getAmigos(usuario);
    }
    
    public void inscribirUsuario(String userName, String password) 
        throws ServerException, ForbiddenActionException
    {
        Servidor.logMessage("Registrando usuario "+ userName +" con contraseña "+password);

        fbdd.inscribirUsuario(userName, password);
    }

    public void modificarContrasena(String userName, String oldPassword, String newPassword)
        throws ServerException, AuthException
    {
        autenticarUsuario(userName, oldPassword);

        Servidor.logMessage("Actualizando la contraseña del usuario "+ userName +" a "+newPassword);

        fbdd.modificarContrasena(userName, newPassword);
    }

    public void conectarCliente(String userName, String password, CallbackHandlerInterface cliente, SecretKey Nonce) 
        throws ServerException, AuthException
    {
        autenticarUsuario(userName, password);

        Usuario nuevoUsuario = new Usuario(userName, cliente);

        SecretKey token = Encriptado.generarClave();
        try {
            cliente.conectarAcknowledgement(Nonce, token);
        } catch (RemoteException err) {
            Servidor.logMessage("Error de conexion con el nuevo usuario. Abortando...");
            throw new ServerException("El servidor no pudo comunicarse con el cliente.");
        }

        Servidor.addUsuario(nuevoUsuario, token);
        Servidor.notificarSolicitudesPendientes(nuevoUsuario);  

        Set<String> amigos = getAmigos(userName);
        for(String amigo : amigos) {
            Usuario usrAmigo = Servidor.getUsuario(amigo);
            
            if(usrAmigo == null) // no está en linea
                continue;

            SecretKey clavePrivada = Encriptado.generarClave();
            try {
                nuevoUsuario.getReferencia().conectarAmigo(Servidor.getToken(nuevoUsuario), usrAmigo, clavePrivada);
            } catch(RemoteException err) {
                Servidor.logMessage("Error de conexion con el nuevo usuario. Abortando...");
                Servidor.removeUsuario(userName);
                Servidor.notificarCierreSesion(userName);
                throw new ServerException("El servidor no pudo comunicarse con el cliente.");
            }
        
            try {
                usrAmigo.getReferencia().conectarAmigo(Servidor.getToken(usrAmigo), nuevoUsuario, clavePrivada);
            } catch (RemoteException err) {
                Servidor.logMessage("Error al conectar con el amigo "+ amigo+". Continuando...");
                continue;
            }
            
        }
    }

    public void cerrarSesion(String userName, SecretKey token) 
        throws ServerException, AuthException
    {
        Servidor.checkToken(userName, token);

        Servidor.notificarCierreSesion(userName);
        Servidor.removeUsuario(userName);
    }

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

    public void rechazarSolicitudAmistad(String userName, SecretKey token, String solicitante) 
        throws ServerException, AuthException, ForbiddenActionException
    {
        Servidor.checkToken(userName, token);

        Servidor.logMessage("Eliminando solicitud de amistad de "+solicitante+" a "+userName+" por rechazo de "+userName);
        
        fbdd.eliminarSolicitudAmistad(solicitante, userName);        
    }

    public void cancelarSolicitudAmistad(String userName, SecretKey token, String destinatario) 
        throws ServerException, AuthException, ForbiddenActionException
    {
        Servidor.checkToken(userName, token);

        Servidor.logMessage("Eliminando solicitud de amistad de "+userName+" a "+destinatario+" por rechazo de "+userName);
        
        fbdd.eliminarSolicitudAmistad(userName, destinatario);
    }

    public void eliminarAmistad(String userName, SecretKey token, String amigo) 
        throws ServerException, AuthException, ForbiddenActionException
    {
        Servidor.checkToken(userName, token);

        Servidor.logMessage("Eliminando amistad entre "+userName+" y "+amigo+" por rechazo de "+userName);
        
        fbdd.eliminarAmistad(userName, amigo);

        Usuario usrSolicitante = Servidor.getUsuario(amigo);
        Usuario usrAmigo = Servidor.getUsuario(userName);

        try {
        if(usrSolicitante != null)
            usrSolicitante.getReferencia().notificarCierreSesion(Servidor.getToken(usrSolicitante), usrAmigo.getUserName());
        if(usrAmigo != null)
            usrAmigo.getReferencia().notificarCierreSesion(Servidor.getToken(usrAmigo), usrSolicitante.getUserName());
        } catch(RemoteException err) {}       
    }
}
