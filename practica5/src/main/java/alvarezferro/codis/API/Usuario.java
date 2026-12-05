package alvarezferro.codis.API;

import java.io.Serializable;

// Clase inmutable que almacena la información de un usuario.
// En la aplicación actual, contiene poca información, pero es de interés
// de cara a lo que serian ampliaciones futuras para añadir p.e. fotos de perfil, o estados.
public class Usuario implements Serializable {
    private final String userName;
    private final CallbackHandlerInterface referencia;

    public Usuario(String userName, CallbackHandlerInterface referencia) {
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
