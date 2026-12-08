package com.jobsite.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Passwords are stored with PBKDF2 (120,000 rounds of HMAC-SHA256 + random salt),
 * which is slow on purpose so stolen hashes are hard to crack.
 * Stored format: "pbkdf2$120000$<base64 hash>".
 * Old v4 accounts (single SHA-256) still log in and are upgraded automatically on login.
 */
public class PasswordUtil {
    private static final int ITERATIONS = 120_000;
    private static final String PREFIX = "pbkdf2$";

    public static String newSalt() {
        byte[] b = new byte[16];
        new SecureRandom().nextBytes(b);
        return Base64.getEncoder().encodeToString(b);
    }

    public static String hash(String password, String salt) {
        return PREFIX + ITERATIONS + "$" + pbkdf2(password, salt, ITERATIONS);
    }

    public static boolean verify(String password, String salt, String stored) {
        if (password == null || stored == null) return false;
        String expected;
        if (stored.startsWith(PREFIX)) {
            String[] parts = stored.split("\\$");
            if (parts.length != 3) return false;
            expected = PREFIX + parts[1] + "$" + pbkdf2(password, salt, Integer.parseInt(parts[1]));
        } else {
            expected = legacySha256(password, salt);
        }
        // constant-time compare (does not leak how many characters matched)
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), stored.getBytes(StandardCharsets.UTF_8));
    }

    /** True for old v4 hashes, so the login servlet can re-save them with PBKDF2. */
    public static boolean needsUpgrade(String stored) {
        return stored == null || !stored.startsWith(PREFIX + ITERATIONS + "$");
    }

    private static String pbkdf2(String password, String salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(StandardCharsets.UTF_8), iterations, 256);
            byte[] out = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(out);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private static String legacySha256(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(md.digest((salt + password).getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
