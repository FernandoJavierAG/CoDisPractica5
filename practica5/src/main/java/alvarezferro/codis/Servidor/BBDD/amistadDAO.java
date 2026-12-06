package alvarezferro.codis.Servidor.BBDD;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

import alvarezferro.codis.API.Excepciones.ForbiddenActionException;
import alvarezferro.codis.API.Excepciones.ServerException;
import alvarezferro.codis.Servidor.Servidor;

// Clase que contine las interacciones con la BDD relativas a amistades y solicitudes de amistad.
public class amistadDAO {
    private FachadaBaseDatos fbdd;
    private java.sql.Connection conexion;

    public amistadDAO(FachadaBaseDatos fbdd, java.sql.Connection conexion) {
        this.fbdd = fbdd;
        this.conexion = conexion;
    }

    // Devuelve el conjunto de amigos de 'usuario'
    public Set<String> getAmigos(String usuario) throws ServerException {
        PreparedStatement stmAmigos=null;
        ResultSet rsAmigos;
        Set<String> resultado= new HashSet<String>();
        
        try{
            stmAmigos=conexion.prepareStatement(
                "select amigo2 from amistad where amigo1 = ?"
            );
            stmAmigos.setString(1, usuario);
            rsAmigos=stmAmigos.executeQuery();
            
            while(rsAmigos.next()){
                resultado.add(rsAmigos.getString("amigo2"));
            }
            
        }catch(SQLException err){
            Servidor.logMessage("No se pudieron obtener obtener los amigos de "+usuario+" de la base de datos:\n\t"+err.getMessage());

            throw new ServerException("No se pudo acceder al registro. Vuelva a intentarlo más tarde.");

        }finally{
            try {
                if(stmAmigos!=null) stmAmigos.close();
            } catch (SQLException err){Servidor.logMessage("Imposible cerrar cursores");}
        }
        
        return resultado;
        
    }

    // Registra una solicitud de amistad de 'solicitante' hacia 'destinatario'
    public void enviarSolicitudAmistad(String solicitante, String destinatario) throws ServerException, ForbiddenActionException {
        PreparedStatement stmSolicitud=null;
        
        try{
            stmSolicitud=conexion.prepareStatement(
                "insert into solicitud_amistad(solicitante, destinatario) values (?, ?)"
            );
            stmSolicitud.setString(1, solicitante);
            stmSolicitud.setString(2, destinatario);
            stmSolicitud.executeUpdate();
           
            conexion.commit();
            
        }catch(SQLException err) {
            Servidor.logMessage("Error al añadir una solicitud de amistad de "+solicitante+" a "+destinatario+":\n\t"+err.getMessage());
            fbdd.tryRollback();

            // Error de integridad genérico
            if("23000".equals(err.getSQLState()))
                throw new ForbiddenActionException("Los usuarios indicados ya tienen una relación de amistad");

            // Violación de una regla de clave foránea.
            if("23503".equals(err.getSQLState()))
                throw new ForbiddenActionException("No existe el usuario indicado");

            // Violación de unicidad. No queremos que se pueda deducir si una solicitud ha sido rechazada o no.
            // asi que en caso de que se envíe una duplicada lo damos por bueno.
            if("23505".equals(err.getSQLState()))
                return;

            throw new ServerException("No se pudo realizar el registro. Vuelva a intentarlo más tarde.");
                
        }finally{
            try {
                if(stmSolicitud != null) stmSolicitud.close();
            } catch (SQLException err){Servidor.logMessage("Imposible cerrar cursores");}
        }
    }

    // Registra la aceptación de una solicitud de amistad pre-existente de 'solicitante' hacia 'destinatario'
    public void aceptarSolicitudAmistad(String destinatario, String solicitante) throws ServerException, ForbiddenActionException {
        PreparedStatement stmCrearAmistad=null;

        try {
            stmCrearAmistad=conexion.prepareStatement(
                "insert into amistad(amigo1, amigo2) values (?, ?), (?, ?)"
            );
            stmCrearAmistad.setString(1, solicitante); stmCrearAmistad.setString(2, destinatario);
            stmCrearAmistad.setString(3, destinatario); stmCrearAmistad.setString(4, solicitante);
            stmCrearAmistad.executeUpdate();

            conexion.commit();

        }catch(SQLException err){
            Servidor.logMessage("Error al añadir una relacion de amistad a la base de datos:\n\t"+err.getMessage());
            fbdd.tryRollback();

            // Error de integridad genérico
            if("23000".equals(err.getSQLState()))
                throw new ForbiddenActionException("No existe una solicitud de amistad de "+solicitante+" hacia "+destinatario+".");

            throw new ServerException("Error al registrar la amistad. Vuelva a intentarlo más tarde.");
                
        }finally{
            try {
                if(stmCrearAmistad!= null) stmCrearAmistad.close();
            } catch (SQLException err){Servidor.logMessage("Imposible cerrar cursores");}
        }
    }

    // Elimina una solicitud de amistad pendiente de 'solicitante' hacia 'destinatario'
    public void eliminarSolicitudAmistad(String solicitante, String destinatario) throws ServerException, ForbiddenActionException {
        PreparedStatement stmEliminarSolicitud=null;

        try {
            stmEliminarSolicitud=conexion.prepareStatement(
                "delete from solicitud_amistad "+
                    "where solicitante = ? and destinatario = ?"
            );
            stmEliminarSolicitud.setString(1, solicitante); stmEliminarSolicitud.setString(2, destinatario);
            stmEliminarSolicitud.executeUpdate();

            conexion.commit();

        }catch(SQLException err){
            Servidor.logMessage("Error al eliminar una solicitud de amistad de la base de datos:\n\t"+err.getMessage());
            fbdd.tryRollback();

            throw new ServerException("Error al eliminar la solicitud. Vuelva a intentarlo más tarde.");
                
        }finally{
            try {
                if(stmEliminarSolicitud!= null) stmEliminarSolicitud.close();
            } catch (SQLException err){Servidor.logMessage("Imposible cerrar cursores");}
        }
    }

    // Elimina una relación de amistad entre "amigo1" y "amigo2"
    public void eliminarAmistad(String amigo1, String amigo2) throws ServerException, ForbiddenActionException {
        PreparedStatement stmEliminarAmistad=null;

        try {
            stmEliminarAmistad=conexion.prepareStatement(  
                "delete from amistad "+
                    "where  (amigo1 = ? and amigo2 = ?) " +
                        "or (amigo2 = ? and amigo1 = ?)"
                                                     );
            stmEliminarAmistad.setString(1, amigo1); stmEliminarAmistad.setString(2, amigo2);
            stmEliminarAmistad.setString(3, amigo1); stmEliminarAmistad.setString(4, amigo2);
            stmEliminarAmistad.executeUpdate();

            conexion.commit();

        }catch(SQLException err){
            Servidor.logMessage("Error al eliminar una relacion de amistad de la base de datos:\n\t"+err.getMessage());
            fbdd.tryRollback();

            throw new ServerException("Error al eliminar la amistad. Vuelva a intentarlo más tarde.");
                
        }finally{
            try {
                if(stmEliminarAmistad!= null) stmEliminarAmistad.close();
            } catch (SQLException err){Servidor.logMessage("Imposible cerrar cursores");}
        }
    }

    // Obtiene el conjunto de solicitudes de amistad pendientes que han sido enviadas a 'destinatario'
    public Set<String> getSolicitudesPendientes(String destinatario) throws ServerException {
        PreparedStatement stmSolicitudes=null;
        ResultSet rsSolicitudes;
        Set<String> resultado= new HashSet<String>();
        
        try{
            stmSolicitudes=conexion.prepareStatement(
                "select solicitante from solicitud_amistad where destinatario = ?"
            );
            stmSolicitudes.setString(1, destinatario);
            rsSolicitudes=stmSolicitudes.executeQuery();
            
            while(rsSolicitudes.next()){
                resultado.add(rsSolicitudes.getString("solicitante"));
            }
            
        }catch(SQLException err){
            Servidor.logMessage("Error al obtener solicitudes de amistad de la base de datos:\n\t"+err.getMessage());
            
            throw new ServerException("No se pudo acceder al registro. Vuelva a intentarlo más tarde.");

        }finally{
            try {
                if(stmSolicitudes != null) stmSolicitudes.close();
            } catch (SQLException err){Servidor.logMessage("Imposible cerrar cursores");}
        }
        
        return resultado;
        
    }
}
