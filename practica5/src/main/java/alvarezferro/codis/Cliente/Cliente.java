package alvarezferro.codis.Cliente;

import java.io.FileWriter;
import java.io.IOException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Set;

import javax.crypto.SecretKey;
import javax.swing.JOptionPane;
import alvarezferro.codis.API.Encriptado;
import alvarezferro.codis.API.Red;
import alvarezferro.codis.API.SignUpHandlerInterface;
import alvarezferro.codis.API.Usuario;
import alvarezferro.codis.Cliente.UI.InicioSesion;
import alvarezferro.codis.Cliente.UI.VentanaPrincipal;

public class Cliente {

    private static final int    LOG_SIZE = 1000;
    private static final String LOG_FILE = "serverLog.txt";

    private static FileWriter logWriter;

    private static SignUpHandlerInterface servidor;

    private static HashMap<String, Usuario> amigos;
    private static HashMap<String, SecretKey> claves;
    private static HashMap<String, MessageLog> chatLogs;
    private static ArrayList<String> listaAmigos;

    private static VentanaPrincipal ventana;

    private static String nuestroUsuario,nuestraContrasena;
    private static ArrayList<String> solicitudes;

    public static void main(String[] args) {

        logWriter = startLogging();
        if(logWriter == null) {
            System.out.println("No se pudo acceder al archivo de registro. Logging deshabilitado.");
        }

        servidor = connectToServer();

        chatLogs = new HashMap<>();
        amigos = new HashMap<>();
        listaAmigos = new ArrayList<>();
        solicitudes = new ArrayList<>();
        claves = new HashMap<>();

        if(servidor == null || amigos == null) {
            return;
        }

        new InicioSesion(servidor);

        java.util.Scanner entrada = new java.util.Scanner(System.in);
        entrada.nextLine();
        String mensaje = "Probando probando";
        javax.crypto.SecretKey clave = Encriptado.generarClave();
        byte[] encriptado = Encriptado.cifrar(mensaje, clave);

        claves.put("Manuel", clave);
        recibirMensaje("Manuel", encriptado);
        
        entrada.nextLine();
        entrada.nextLine();
    }

    private static FileWriter startLogging() {
        FileWriter logWriter;
        try {
            logWriter = new FileWriter(LOG_FILE);
        } catch(IOException err) {
            System.out.println( "Error al acceder al archivo "+LOG_FILE+"\n\t"+err.getMessage());
            return null;
        }
        return logWriter;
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

    public static void setUsuario(String usuario) {
        nuestroUsuario = usuario;
    }

    public static void setContrasena(String contrasena) {
        nuestraContrasena = contrasena;
    }

    public static String getUsuario() {
        return nuestroUsuario;
    }

    public static String getContrasena() {
        return nuestraContrasena;
    }

    public static Set<String> getAmigos() {
        return amigos.keySet();
    }

    public static SecretKey getClave(String amigo) {
        return claves.get(amigo);
    }

    public static void setVentanaPrincipal(VentanaPrincipal ventanaPrincipal) {
        ventana = ventanaPrincipal;
    }

    public static void logMessage(String message) {
        if(logWriter == null)
            return;

        try {
            logWriter.write(message+"\n");
            logWriter.flush();
        } catch(IOException err) {} // Ignoramos.
    }

    public static void recibirMensaje(String interlocutor, byte[] mensajeEncriptado) {
        String mensaje = Encriptado.descifrar(mensajeEncriptado, claves.get(interlocutor));

        MessageLog log = chatLogs.get(interlocutor);
        
        if(log == null) {
            log = new MessageLog(LOG_SIZE);
            chatLogs.put(interlocutor, log);
        }

        log.add(mensaje);
        ventana.recibirMensaje(interlocutor, mensaje);
    }

    public static String getChatLog(String interlocutor) {
        MessageLog logInterlocutor = chatLogs.get(interlocutor);
        if(logInterlocutor != null)
            return logInterlocutor.getFullLog();
        else 
            return "";
    }

    public static void addSolicitud(String solicitante) {
        solicitudes.add(solicitante);
    }

    public static ArrayList<String> getSolicitudes() {
        return solicitudes;
    }

    public static void removeSolicitud(String solicitante) {
        solicitudes.remove(solicitante);
    }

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

}
