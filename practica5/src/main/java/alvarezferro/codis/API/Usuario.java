package alvarezferro.codis.API;

import java.io.Serializable;
import java.rmi.RemoteException;

import javax.crypto.SecretKey;

public class Usuario implements Serializable {
    private final String userName;
    private final CallbackHandlerInterface referencia;

    public Usuario(String userName, CallbackHandlerInterface referencia) {
        this.userName = userName;
        this.referencia = referencia;
    }

    public Usuario(String userName, CallbackHandlerInterface referencia, SecretKey clave) {
        this.userName = userName;
        this.referencia = referencia;
    }

    public String getUserName() {
        return userName;
    }

    public CallbackHandlerInterface getReferencia() {
        return referencia;
    }
}
