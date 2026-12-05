package alvarezferro.codis.API.Excepciones;

public class ServerException extends Exception {
    public ServerException() {
        super("Se ha producido un error en el servidor.");
    }
    
    public ServerException(String message) {
        super(message);
    }
}
