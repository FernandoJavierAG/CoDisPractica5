package alvarezferro.codis.API.Excepciones;

public class ForbiddenActionException extends Exception {
    public ForbiddenActionException() {
        super("Se ha intentado realizar una acción no permitida.");        
    }

    public ForbiddenActionException(String message) {
        super(message);        
    }
    
}
