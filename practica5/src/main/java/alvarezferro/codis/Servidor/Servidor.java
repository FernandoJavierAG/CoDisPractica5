package alvarezferro.codis.Servidor;

import java.io.FileWriter;
import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import javax.crypto.SecretKey;

import alvarezferro.codis.Servidor.BBDD.FachadaBaseDatos;
import alvarezferro.codis.API.Red;
import alvarezferro.codis.API.Usuario;
import alvarezferro.codis.API.Excepciones.AuthException;
import alvarezferro.codis.API.Excepciones.ServerException;

public class Servidor {

    private static final String LOG_FILE="serverLog.txt";

    private static FileWriter logWriter;

    private static FachadaBaseDatos fbdd;
    private static Registry registroRMI;
    private static SignUpHandler objetoServidor;

    private static Map<String, Usuario> Usuarios;
    private static Map<String, SecretKey> Tokens;

    public static void main(String[] args) {

        logWriter = startLogging();

        initDataStructures();
        
        fbdd = connectToDatabase();

        objetoServidor = publishServerObject();

        if(fbdd == null || objetoServidor == null) {
            System.out.println("Error critico en la creación del servidor, saliendo...");
            freeResources();
            return;
        }

        awaitShutdown();

        freeResources();
    }

    private static FileWriter startLogging() {
        FileWriter logWriter;
        try {
            logWriter = new FileWriter(LOG_FILE);
        } catch(IOException err) {
            System.out.println( "Error al acceder al archivo "+LOG_FILE+"\n\t"+err.getMessage());
            System.out.println("Logging deshabilitado.");
            return null;
        }
        return logWriter;
    }

    private static void initDataStructures() {
        Usuarios = new HashMap<>();
        Tokens = new HashMap<>();
    }

    private static Registry startRegistry() {
        Registry registroRMI;

        try {
        registroRMI = LocateRegistry.createRegistry(Red.PUERTO_REGISTRO);
        } catch (RemoteException errCre) {
            System.out.println("Non se puido crear o rexistro RMI.");
            return null;
        }
        System.out.println("Rexistro RMI creado con exito.");
        return registroRMI;
    }

    private static FachadaBaseDatos connectToDatabase() {
        FachadaBaseDatos fbdd;
        try {
            fbdd = new FachadaBaseDatos();
        } catch(SQLException err) {
            System.out.println("Error en la conexion con la base de datos:\n\t"+err.getMessage());
            return null;
        }
        return fbdd;
    }

    private static SignUpHandler publishServerObject() {
        registroRMI = startRegistry();
        if(registroRMI == null)
            return null;

        SignUpHandler objetoServidor;
        try {
            objetoServidor = new SignUpHandler(fbdd);
        } catch(RemoteException err) {
            System.out.println("Error al crear nuestra referencia remota:\n\t"+err.getMessage());
            return null;
        }

        try {
            registroRMI.rebind("rmi://"+Red.IP_SERVIDOR+":"+Red.PUERTO_REGISTRO+"/"+Red.NAME_SERVIDOR_OBJ, objetoServidor);
        } catch(RemoteException err ) {
            System.out.println("Error al publicar el objeto servidor.\n\t"+err.getMessage());
            return null;
        }
        return objetoServidor;
    }

    private static void awaitShutdown() {
        Scanner entrada = new Scanner(System.in);
        System.out.println("Servidor listo y emitiendo. Introduzca \"exit\" para salir.");
        logMessage("Servidor iniciado.\n");
        
        while(true) 
            if(entrada.nextLine().equals("exit")) {
                break;
            }
        entrada.close();
    }

    private static void freeResources() {
        if(registroRMI == null)
            return;

        try {
            registroRMI.unbind("rmi://"+Red.IP_SERVIDOR+":"+Red.PUERTO_REGISTRO+"/"+Red.NAME_SERVIDOR_OBJ);
        } catch (RemoteException | NotBoundException err) {}

        try {
        if(objetoServidor != null)
                UnicastRemoteObject.unexportObject(objetoServidor, false);
        } catch(RemoteException err) {}

        try {
            UnicastRemoteObject.unexportObject(registroRMI, false);
        } catch(RemoteException err) {}

        if(fbdd != null)
            fbdd.cerrarConexion();
        
    }

    // -- Setters, Getters, et al -- 

    // Usuarios
    protected static void addUsuario(Usuario usuario, SecretKey token) {
        Usuarios.put(usuario.getUserName(), usuario);
        Tokens.put(usuario.getUserName(), token);

        logMessage("Usuario "+usuario.getUserName()+" en linea.");
    }

    protected static Usuario getUsuario(String userName) {
        return Usuarios.get(userName);
    }

    protected static void removeUsuario(String usuario) {
        Usuarios.remove(usuario);
        Tokens.remove(usuario);
    }


    // Tokens
    protected static SecretKey getToken(String userName) {
        return Tokens.get(userName);
    }

    protected static SecretKey getToken(Usuario user) {
        return Tokens.get(user.getUserName());
    }



    // -- Funciones del sistema --
    
    // Registra un mensaje en el archivo de logs.
    public static void logMessage(String message) {
        if(logWriter == null)
            return;
        try {
            logWriter.write(message+"\n");
            logWriter.flush();
        } catch(IOException err) {} // Ignoramos.
    }

    // Comprueba la validez de un token de sesión comparándolo
    // con el que se le asignó al usuario en el inicio de sesión.
    public static void checkToken(String userName, SecretKey token) throws AuthException {
        SecretKey claveAlmacenada = Tokens.get(userName);
        if(claveAlmacenada == null || !claveAlmacenada.equals(token)) {
            logMessage("Error en la comprobación de un token proveniente de "+userName+".");
            throw new AuthException("El token de sesión enviado es incorrecto. Reinicie su cliente.");
            }
    }

    // Comprueba los credenciales del usuario, y lanza una excepción en caso de error.
    public static void autenticarUsuario(String userName, String password) throws ServerException, AuthException {
        Servidor.logMessage("Autenticando usuario "+ userName +" con contraseña "+password);

        fbdd.autenticarUsuario(userName, password);
    }
    
    // Devuelve el conjunto de amigos de un usuario.
    public static Set<String> getAmigos(String usuario) throws ServerException {
        return fbdd.getAmigos(usuario);
    }

    // Notifica a un usuario las solicitudes de amistad que tiene pendientes.
    public static void notificarSolicitudesPendientes(Usuario usuario) {
        logMessage("Notificando solicitudes de amistad pendientes de "+usuario+"...");
        try {
        Set<String> solicitudesPendientes = fbdd.getSolicitudesPendientes(usuario.getUserName());;
        for(String solicitante : solicitudesPendientes) 
                usuario.getReferencia().notificarSolicitudAmistad(Tokens.get(usuario.getUserName()), solicitante);
        } catch(RemoteException | ServerException err) {}
    }

    // Notifica el cierre de sesión de un usuario a todos sus amigos.
    public static void notificarCierreSesion(String usuario) {
       logMessage("Notificando el cierre de sesion de "+usuario+"...");

       Set<String> amigos;
        try {
            amigos = getAmigos(usuario);
        } catch(ServerException err) {
            logMessage("Error de servidor al notificar el inicio de sesion de "+usuario+".");
            return;
        }

        for(String amigo : amigos) {
            try {
                Usuario amigoUsr;
                if((amigoUsr =getUsuario(amigo)) != null) {
                    amigoUsr.getReferencia().notificarCierreSesion(Tokens.get(amigo), usuario);
                }
            } catch(RemoteException err) {
               logMessage("\tUsuario "+amigo+" no accesible a la hora de notificar cierre de sesion.");
            }
        }

       removeUsuario(usuario);
    }
}