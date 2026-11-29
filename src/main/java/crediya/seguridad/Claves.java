package crediya.seguridad;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Las claves no se guardan: se guarda un hash PBKDF2 con una sal aleatoria.
 * Formato: pbkdf2$iteraciones$sal$hash
 */
public final class Claves {

    private static final int ITERACIONES = 210_000;
    private static final int BITS = 256;

    private Claves() {
    }

    public static String generarHash(String clave) {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        Base64.Encoder base64 = Base64.getEncoder();
        return "pbkdf2$" + ITERACIONES + "$" + base64.encodeToString(sal) + "$"
                + base64.encodeToString(derivar(clave, sal, ITERACIONES));
    }

    public static boolean coincide(String clave, String guardado) {
        String[] partes = guardado == null ? new String[0] : guardado.split("\\$");
        if (partes.length != 4 || !partes[0].equals("pbkdf2")) {
            return false;
        }
        byte[] sal = Base64.getDecoder().decode(partes[2]);
        byte[] esperado = Base64.getDecoder().decode(partes[3]);
        return MessageDigest.isEqual(esperado, derivar(clave, sal, Integer.parseInt(partes[1])));
    }

    private static byte[] derivar(String clave, byte[] sal, int iteraciones) {
        PBEKeySpec datos = new PBEKeySpec(clave.toCharArray(), sal, iteraciones, BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(datos).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Java no pudo cifrar la clave.", e);
        } finally {
            datos.clearPassword();
        }
    }
}
