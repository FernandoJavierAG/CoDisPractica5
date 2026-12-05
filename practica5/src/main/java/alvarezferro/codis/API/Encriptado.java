package alvarezferro.codis.API;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;

// Clase que provee los mecanismos de encriptación de la aplicación.
public class Encriptado {
    
    // Usamos criptografía simétrica, ya que aceptamos el riesgo de ataques del tipo MitM.
    private static final String PROVIDER = "AES";
    private static final String METHOD = "CBC";
    private static final String PADDING = "PKCS5Padding";

    private static final int KEY_LENGTH = 128;
    private static final int IV_LENGTH = 16;
    

    public static SecretKey generarClave() {
        KeyGenerator generador; 
        SecretKey clave;

        try {
        generador = KeyGenerator.getInstance(PROVIDER);
        } catch(NoSuchAlgorithmException err) {
            return null;
        }

        generador.init(KEY_LENGTH);

        clave = generador.generateKey();

        return clave;
    }

    // El método CBC (y otros) requiere un bloque de información aleatoria para
    // encriptar el primer bloque de los datos encriptados (Initialization Vector, o IV).
    private static IvParameterSpec generarIV() {
        byte[] iv = new byte[IV_LENGTH];

        new SecureRandom().nextBytes(iv);

        return new IvParameterSpec(iv);
    }

    public static byte[] cifrar(String mensaje, SecretKey clave) {
        byte[] mensajeCifradoConIV;

        try {
            Cipher cifrador = Cipher.getInstance(PROVIDER+"/"+METHOD+"/"+PADDING);
            IvParameterSpec IV = generarIV();

            cifrador.init(Cipher.ENCRYPT_MODE, clave, IV);
            
            byte[] mensajeCifrado = cifrador.doFinal(mensaje.getBytes());

            mensajeCifradoConIV = new byte[mensajeCifrado.length+IV_LENGTH];
            System.arraycopy(IV.getIV(), 0, mensajeCifradoConIV, 0, IV_LENGTH);
            System.arraycopy(mensajeCifrado, 0, mensajeCifradoConIV, IV_LENGTH, mensajeCifrado.length);
        } catch (Exception err) {
            return null;
        }
        
        return mensajeCifradoConIV;
    }

    public static String descifrar(byte[] mensajeEncriptado, SecretKey clave) {
        String mensajeDescifrado;
        try {
            Cipher cifrador = Cipher.getInstance(PROVIDER+"/"+METHOD+"/"+PADDING);
            IvParameterSpec IV = new IvParameterSpec(Arrays.copyOfRange(mensajeEncriptado, 0, IV_LENGTH));
            
            cifrador.init(Cipher.DECRYPT_MODE, clave, IV);

            mensajeDescifrado = new String(cifrador.doFinal(Arrays.copyOfRange(mensajeEncriptado, IV_LENGTH, mensajeEncriptado.length)));

        } catch(Exception err) {
            return null;
        }
        
        return mensajeDescifrado;
    }
}
