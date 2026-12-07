package co.edu.sena.bibliotecadigital.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Calcula el resumen SHA-256 de las contraseñas, con una sal aleatoria por
 * usuario, para no guardarlas nunca en texto plano.
 */
public final class CifradoClave {

    private static final int BYTES_SAL = 16;
    private static final SecureRandom GENERADOR = new SecureRandom();

    private CifradoClave() {
    }

    /** Crea una sal aleatoria de 16 bytes (32 caracteres hexadecimales). */
    public static String generarSal() {
        byte[] sal = new byte[BYTES_SAL];
        GENERADOR.nextBytes(sal);
        return HexFormat.of().formatHex(sal);
    }

    /** Devuelve el resumen SHA-256 (64 caracteres hexadecimales) de sal + clave. */
    public static String calcularHash(String clave, String sal) {
        try {
            MessageDigest resumen = MessageDigest.getInstance("SHA-256");
            byte[] bytes = resumen.digest((sal + clave).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible en esta JVM", e);
        }
    }

    /** Indica si la clave escrita corresponde al resumen guardado. */
    public static boolean verificar(String clave, String sal, String hashGuardado) {
        return MessageDigest.isEqual(
                calcularHash(clave, sal).getBytes(StandardCharsets.UTF_8),
                hashGuardado.getBytes(StandardCharsets.UTF_8));
    }
}
