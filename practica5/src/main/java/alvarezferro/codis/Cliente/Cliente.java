package alvarezferro.codis.Cliente;

import java.io.FileWriter;
import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;

import javax.crypto.SecretKey;
import javax.swing.JOptionPane;
import alvarezferro.codis.API.Encriptado;
import alvarezferro.codis.API.Red;
import alvarezferro.codis.API.SignUpHandlerInterface;
import alvarezferro.codis.API.Usuario;
import alvarezferro.codis.API.Excepciones.AuthException;
import alvarezferro.codis.Cliente.UI.InicioSesion;
import alvarezferro.codis.Cliente.UI.VentanaPrincipal;

public class Cliente {

    private static final int LOG_SIZE = 1000;

    private static SecretKey Nonce; 

    private static SignUpHandlerInterface servidor;
    private static SecretKey tokenServidor;

    private static String nuestroUsuario;

    private static HashMap<String, Usuario> amigos;
    private static HashMap<String, SecretKey> claves;
    private static HashMap<String, MessageLog> chatLogs;
    private static ArrayList<String> solicitudes;
    private static ArrayList<String> listaAmigos;

    private static VentanaPrincipal ventana;

    public static void main(String[] args) {
        servidor = connectToServer();

        initDataStructures();

        if(servidor == null) {
            return;
        }

        new InicioSesion(servidor);
    }

    private static SignUpHandlerInterface connectToServer() {
        Registry registroRMI;
        try {
            registroRMI = LocateRegistry.getRegistry(Red.IP_SERVIDOR, Red.PUERTO_REGISTRO);

        } catch(RemoteException err) {
            JOptionPane.showMessageDialog(null, 
                "No se pudo conectar con el registroRMI"+
                "\t"+err.getMessage()
            );
            return null;
        }

        SignUpHandlerInterface servidor;
        try {
            Object ref = registroRMI.lookup("rmi://"+Red.IP_SERVIDOR+":"+Red.PUERTO_REGISTRO+"/"+Red.NAME_SERVIDOR_OBJ);

            if(! (ref instanceof SignUpHandlerInterface) ) {
                throw new IllegalArgumentException("Objeto servidor es de la clase "+ref.getClass());
            }

            servidor = (SignUpHandlerInterface) ref;

        } catch (RemoteException | NotBoundException | IllegalArgumentException err) {
            JOptionPane.showMessageDialog(null,
                "Error al obtener el objeto servidor"+
                        "\n\t"+err.getMessage());
            return null;
        }

        return servidor;
    }

    private static void initDataStructures() {
        chatLogs = new HashMap<>();
        amigos = new HashMap<>();
        claves = new HashMap<>();
        solicitudes = new ArrayList<>();
        listaAmigos = new ArrayList<>();
    }

    // -- Getters, Setters et al. --

    // Nonce
    public static void generateNonce() {
        Nonce = Encriptado.generarClave();
    }

    public static SecretKey getNonce() {
        return Nonce;
    }

    // Token
    public static void setToken(SecretKey token) {
        tokenServidor = token;
    }

    public static SecretKey getToken() {
        return tokenServidor;
    }

    // Amigos
    public static Set<String> getAmigos() {
        return amigos.keySet();
    }

    public static void addAmigo(Usuario amigo, SecretKey clave) {
        amigos.put(amigo.getUserName(), amigo);
        claves.put(amigo.getUserName(), clave);
    }

    public static Usuario getAmigo(String username) {
        return amigos.get(username);
    }

    public static void removeAmigo(String amigo) {
        amigos.remove(amigo);
    }


    // Claves
    public static SecretKey getClave(String amigo) {
        return claves.get(amigo);
    }


    // Usuario
    public static void setUsuario(String usuario) {
        nuestroUsuario = usuario;
    }

    public static String getUsuario() {
        return nuestroUsuario;
    }


    // Chatlogs
    public static String getChatLog(String interlocutor) {
        MessageLog logInterlocutor = chatLogs.get(interlocutor);
        if(logInterlocutor != null) {
            String fullLog = logInterlocutor.getFullLog();
            logInterlocutor.clear();
            return fullLog;
        }
        else 
            return "";
    }

    public static String getAndPreserveChatLog(String interlocutor) {
        MessageLog logInterlocutor = chatLogs.get(interlocutor);
        if(logInterlocutor != null)
            return logInterlocutor.getFullLog();
        else 
            return "";
    }

    // Solicitudes
    public static void addSolicitud(String solicitante) {
        solicitudes.add(solicitante);
    }

    public static ArrayList<String> getSolicitudes() {
        return solicitudes;
    }

    public static void removeSolicitud(String solicitante) {
        solicitudes.remove(solicitante);
    }

    // Lista completa de amigos
    public static void addToListaAmigos(String amigo) {
        listaAmigos.remove(amigo);
    }

    public static void removeFromListaAmigos(String amigo) {
        listaAmigos.add(amigo);
    }

    public static ArrayList<String> getListaAmigos() {
        return listaAmigos;
    }

    public static void setListaAmigos(ArrayList<String> amigos) {
        listaAmigos = amigos;
    }


    // Ventana principal
    public static void setVentanaPrincipal(VentanaPrincipal ventanaPrincipal) {
        ventana = ventanaPrincipal;
    }



    // -- Funciones del sistema --

    // Comprueba la validez de un token, esto es, si coincide
    // con el recibido del servidor al principio de la sesión.
    public static void checkToken(SecretKey token) throws AuthException {
        if(tokenServidor == null || !tokenServidor.equals(token)) {
            throw new AuthException(
                "El token enviado por el servidor es incorrecto. Se recomienda que reinicie su cliente."
            );
        }
    }

    // Registra la recepción de un mensaje proveniente de 'interlocutor.'
    public static void recibirMensaje(String interlocutor, byte[] mensajeEncriptado) {
        // El mensaje recibido debe ser desencriptado.
        String mensaje = Encriptado.descifrar(mensajeEncriptado, claves.get(interlocutor));

        if(mensaje == null) // Se ha producido un error de desencriptación, habitualmente por el uso de un clave erronea. 
            return; // Ignoramos el mensaje, ya que no viene del remitente correcto.

        MessageLog log = chatLogs.get(interlocutor);
        if(log == null) {
            log = new MessageLog(LOG_SIZE);
            chatLogs.put(interlocutor, log);
        }

        log.add(mensaje);
        ventana.recibirMensaje(interlocutor, mensaje);
    }

    

    

}
