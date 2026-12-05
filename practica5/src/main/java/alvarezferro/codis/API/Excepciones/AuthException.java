package alvarezferro.codis.API.Excepciones;

public class AuthException extends Exception {
    public AuthException() {
        super("Se ha producido un error de autenticacion.");
    }
    
    public AuthException(String message) {
        super(message);
    }
    
}
