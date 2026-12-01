package util;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hashing password SIKURSUS (PBKDF2).
 * Format tersimpan di kolom users.password_hash:
 *     iterasi:salt(Base64):hash(Base64)
 * contoh: 120000:D5NpEN+NaKqvbMvg/DYuyA==:6P5j/mjMDxyz...
 * Password TIDAK PERNAH disimpan sebagai teks biasa.
 */
public final class PasswordUtil {

    public static final int ITERASI = 120000;
    private static final int PANJANG_SALT = 16;
    private static final int PANJANG_HASH_BIT = 256;
    private static final String ALGO_BARU = "PBKDF2WithHmacSHA256";
    private static final String[] ALGO_VERIFIKASI = {
        "PBKDF2WithHmacSHA256", "PBKDF2WithHmacSHA1", "PBKDF2WithHmacSHA512"
    };

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /** Membuat hash baru dari password teks biasa. */
    public static String hash(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password tidak boleh null");
        }
        byte[] salt = new byte[PANJANG_SALT];
        RANDOM.nextBytes(salt);
        byte[] h = pbkdf2(ALGO_BARU, password, salt, ITERASI, PANJANG_HASH_BIT);
        Base64.Encoder enc = Base64.getEncoder();
        return ITERASI + ":" + enc.encodeToString(salt) + ":" + enc.encodeToString(h);
    }

    /** Memeriksa password teks biasa terhadap hash tersimpan. */
    public static boolean verify(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }
        String[] p = stored.split(":");
        if (p.length != 3) {
            return false;
        }
        try {
            int iterasi = Integer.parseInt(p[0].trim());
            byte[] salt = Base64.getDecoder().decode(p[1].trim());
            byte[] expected = Base64.getDecoder().decode(p[2].trim());
            if (iterasi <= 0 || expected.length == 0) {
                return false;
            }
            // Algoritma dicoba berurutan agar hash lama tetap bisa dipakai login.
            for (String algo : ALGO_VERIFIKASI) {
                byte[] actual;
                try {
                    actual = pbkdf2(algo, password, salt, iterasi, expected.length * 8);
                } catch (RuntimeException ex) {
                    continue;
                }
                if (MessageDigest.isEqual(expected, actual)) {
                    return true;
                }
            }
            return false;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** true jika hash tersimpan memakai iterasi lebih rendah dari standar saat ini. */
    public static boolean needsRehash(String stored) {
        if (stored == null) {
            return true;
        }
        String[] p = stored.split(":");
        if (p.length != 3) {
            return true;
        }
        try {
            return Integer.parseInt(p[0].trim()) < ITERASI;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    private static byte[] pbkdf2(String algo, String password, byte[] salt,
            int iterasi, int bit) {
        try {
            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(), salt, iterasi, bit);
            try {
                return SecretKeyFactory.getInstance(algo)
                        .generateSecret(spec).getEncoded();
            } finally {
                spec.clearPassword();
            }
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Hashing gagal: " + e.getMessage(), e);
        }
    }

    static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }
}
