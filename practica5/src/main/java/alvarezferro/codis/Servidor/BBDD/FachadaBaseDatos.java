//El "main" pero de la base de datos

package alvarezferro.codis.Servidor.BBDD;

import java.sql.SQLException;
import java.util.Properties;
import java.util.Set;

import alvarezferro.codis.API.Excepciones.AuthException;
import alvarezferro.codis.API.Excepciones.ForbiddenActionException;
import alvarezferro.codis.API.Excepciones.ServerException;
import alvarezferro.codis.Servidor.Servidor;

// Clase que encapsula las interacciones con la BDD. Delega sus funciones a distintas clases DAO.
public class FachadaBaseDatos {
    private java.sql.Connection conexion;

    private usuarioDAO daoUsuario;
    private amistadDAO daoAmistad;

    // Inicializacion:
    public FachadaBaseDatos () throws java.sql.SQLException {
            Properties usuario = new Properties();

            usuario.setProperty("user", "aplicacion");
            usuario.setProperty("password", "");
            
            String url = 
                    "jdbc:"+"postgresql"+"://"+
                    "192.168.56.101:"+
                    "5432/"+
                    "p2p"
                ;

            System.out.println("Conectando con la base de datos:");
            System.out.println("\tURL:"+url);
            System.out.println("\tUsuario:"+usuario);

            this.conexion=java.sql.DriverManager.getConnection(url, usuario);  
            this.conexion.setAutoCommit(false);

            this.daoUsuario = new usuarioDAO(this, conexion);
            this.daoAmistad = new amistadDAO(this, conexion);
    }

    public void inscribirUsuario(String userName, String password) throws ServerException, ForbiddenActionException {
        daoUsuario.inscribirUsuario(userName, password);
    }

    public void modificarContrasena(String userName, String newPassword) throws ServerException {
        daoUsuario.modificarContrasena(userName, newPassword);
    }

    public void autenticarUsuario(String userName, String password) throws ServerException, AuthException {
        daoUsuario.autenticarUsuario(userName, password);
    }

    public Set<String> getAmigos(String usuario) throws ServerException {
        return daoAmistad.getAmigos(usuario);
    }

    public void enviarSolicitudAmistad(String solicitante, String destinatario) throws ServerException, ForbiddenActionException {
        daoAmistad.enviarSolicitudAmistad(solicitante, destinatario);
    }

    public void aceptarSolicitudAmistad(String destinatario, String solicitante) throws ServerException, ForbiddenActionException {
        daoAmistad.aceptarSolicitudAmistad(destinatario, solicitante);
    }

    public void eliminarSolicitudAmistad(String solicitante, String destinatario) throws ServerException, ForbiddenActionException {
        daoAmistad.eliminarSolicitudAmistad(solicitante, destinatario);
    }

    public void eliminarAmistad(String amigo1, String amigo2) throws ServerException, ForbiddenActionException {
        daoAmistad.eliminarAmistad(amigo1, amigo2);
    }

    public Set<String> getSolicitudesPendientes(String destinatario) throws ServerException {
        return daoAmistad.getSolicitudesPendientes(destinatario);    
    }

    public void cerrarConexion() {
        try {
            this.conexion.close();
        } catch(SQLException err) {
            Servidor.logMessage("Error al cerrar la conexion con las base de datos.");
        }
        conexion=null;
    }

    protected void tryRollback() {
        for(int i = 1; i <= 3; i++) try {
            conexion.rollback();
            break;
        } catch (SQLException error) {
            if(i == 3)
                Servidor.logMessage("Error grave. No se ha podido hacer rollback. Es posible que la BDD este en un estado inconsistente.");
            else
                Servidor.logMessage("Error al hacer rollback. Reintentando...");
        }
    }
    
}
    
