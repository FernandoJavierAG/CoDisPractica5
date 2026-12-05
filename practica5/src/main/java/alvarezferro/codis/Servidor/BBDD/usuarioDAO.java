package alvarezferro.codis.Servidor.BBDD;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import alvarezferro.codis.API.Excepciones.AuthException;
import alvarezferro.codis.API.Excepciones.ForbiddenActionException;
import alvarezferro.codis.API.Excepciones.ServerException;
import alvarezferro.codis.Servidor.Servidor;

// Clase que contiene las interacciones con BDD relativas a usuarios
public class usuarioDAO {
    private FachadaBaseDatos fbdd;
    private java.sql.Connection conexion;

    public usuarioDAO(FachadaBaseDatos fbdd, java.sql.Connection conexion) {
        this.fbdd = fbdd;
        this.conexion = conexion;
    }

    // Añade un nuevo usuario al sistema.
    public void inscribirUsuario(String userName, String password) throws ServerException, ForbiddenActionException {
        PreparedStatement stmInscripcion=null;

        try{
            stmInscripcion=conexion.prepareStatement(
                "insert into usuario (nombre, password) values (?, ?)"
            );
            stmInscripcion.setString(1, userName);
            stmInscripcion.setString(2, password);
            stmInscripcion.executeUpdate();

            conexion.commit();
            
        } catch(SQLException err){
            Servidor.logMessage("Error al inscribir un usuario:\n\t"+err.getMessage());
            fbdd.tryRollback();

            // Violación de una regla de unicidad.
            if("23505".equals(err.getSQLState()))
                throw new ForbiddenActionException("El nombre de usuario indicado ya está en uso");
            else
                throw new ServerException("No se pudo realizar el registro. Vuelva a intentarlo más tarde.");

        }finally{
            try {
                if(stmInscripcion!= null) stmInscripcion.close();
            } catch (SQLException err){Servidor.logMessage("Imposible cerrar cursores");}
        }
    }

    // Modifica la contraseña del usuario
    public void modificarContrasena(String userName, String newPassword) throws ServerException {
        PreparedStatement stmActualizacion = null;

        try{
            stmActualizacion=conexion.prepareStatement(
                "update usuario set password = ? where nombre = ?"
            );
            stmActualizacion.setString(1, newPassword);
            stmActualizacion.setString(2, userName);
            stmActualizacion.executeUpdate();

            conexion.commit();
            
        }catch(SQLException err){
            Servidor.logMessage("Error al modificar la contraseña del usuario "+userName+" a "+newPassword+":\n\t"+err.getMessage());
            fbdd.tryRollback();

            throw new ServerException("No se pudo realizar el registro. Vuelva a intentarlo más tarde.");

        }finally{
            try {
                if(stmActualizacion!= null) stmActualizacion.close(); 
            } catch (SQLException err){Servidor.logMessage("Imposible cerrar cursores");}
        }
    }

    // Comprueba los credenciales de un usuario, y lanza una excepción si hay un error.
    public void autenticarUsuario(String userName, String password) throws ServerException, AuthException {
        PreparedStatement stmUsuario=null;
        ResultSet rsUsuario;

        try {
            stmUsuario = conexion.prepareStatement(
                "select nombre, password from usuario where nombre = ? "
            );
            stmUsuario.setString(1, userName);
            rsUsuario = stmUsuario.executeQuery();

            if(!rsUsuario.next() || !rsUsuario.getString("password").equals(password))
                throw new AuthException("El usuario o contraseña indicados son incorrectos.");

        } catch(SQLException err){
            Servidor.logMessage("Error al acceder al autenticar al usuario"+userName+"con contraseña"+password+":\n\t"+err.getMessage());

            throw new ServerException("No se pudo acceder al registro. Vuelva a intentarlo más tarde.");

        } finally{
            try {
                if(stmUsuario!= null) stmUsuario.close();
            } catch (SQLException err){Servidor.logMessage("Imposible cerrar cursores");}
        }
    }
}
