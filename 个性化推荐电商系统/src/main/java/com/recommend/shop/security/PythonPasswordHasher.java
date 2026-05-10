package com.recommend.shop.security;

import org.bouncycastle.crypto.generators.SCrypt;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

@Component
public class PythonPasswordHasher {

    private static final String SALT_CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int DEFAULT_SALT_LENGTH = 16;

    public String hash(String password) {
        String salt = randomSalt(DEFAULT_SALT_LENGTH);
        String method = "scrypt:32768:8:1";
        byte[] digest = scrypt(password, salt, 32768, 8, 1, 64);
        return method + "$" + salt + "$" + toHex(digest);
    }

    public boolean verify(String password, String hashed) {
        if (password == null || hashed == null || hashed.isBlank()) {
            return false;
        }
        String[] parts = hashed.split("\\$", 3);
        if (parts.length != 3) {
            return false;
        }
        String method = parts[0];
        String salt = parts[1];
        String expected = parts[2];
        byte[] actual;
        if (method.startsWith("pbkdf2:")) {
            actual = verifyPbkdf2(password, salt, expected, method);
        } else if (method.startsWith("scrypt:")) {
            actual = verifyScrypt(password, salt, expected, method);
        } else {
            return false;
        }
        if (actual == null) {
            return false;
        }
        byte[] expectedBytes = hexToBytes(expected);
        return MessageDigest.isEqual(actual, expectedBytes);
    }

    private byte[] verifyPbkdf2(String password, String salt, String hashHex, String method) {
        String[] parts = method.split(":");
        String digestName = parts.length >= 2 ? parts[1] : "sha256";
        int iterations = parts.length >= 3 ? parsePositive(parts[2], 1_000_000) : 1_000_000;
        if (!"sha256".equalsIgnoreCase(digestName)) {
            return null;
        }
        int keyLengthBits = hashHex.length() * 4;
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(StandardCharsets.UTF_8), iterations, keyLengthBits);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } catch (Exception ex) {
            return null;
        }
    }

    private byte[] verifyScrypt(String password, String salt, String hashHex, String method) {
        String[] parts = method.split(":");
        if (parts.length < 4) {
            return null;
        }
        int n = parsePositive(parts[1], 32768);
        int r = parsePositive(parts[2], 8);
        int p = parsePositive(parts[3], 1);
        int keyLen = hashHex.length() / 2;
        return scrypt(password, salt, n, r, p, keyLen);
    }

    private byte[] scrypt(String password, String salt, int n, int r, int p, int keyLen) {
        try {
            return SCrypt.generate(
                password.getBytes(StandardCharsets.UTF_8),
                salt.getBytes(StandardCharsets.UTF_8),
                n,
                r,
                p,
                keyLen
            );
        } catch (Exception ex) {
            return null;
        }
    }

    private String randomSalt(int length) {
        SecureRandom secureRandom = new SecureRandom();
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = secureRandom.nextInt(SALT_CHARS.length());
            builder.append(SALT_CHARS.charAt(index));
        }
        return builder.toString();
    }

    private int parsePositive(String value, int fallback) {
        try {
            int parsed = Integer.parseInt(value);
            return parsed > 0 ? parsed : fallback;
        } catch (Exception ex) {
            return fallback;
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            String hex = Integer.toHexString(b & 0xff);
            if (hex.length() == 1) {
                builder.append(0);
            }
            builder.append(hex);
        }
        return builder.toString();
    }

    private byte[] hexToBytes(String text) {
        if (text == null || text.length() % 2 != 0) {
            return new byte[0];
        }
        byte[] out = new byte[text.length() / 2];
        for (int i = 0; i < out.length; i++) {
            int index = i * 2;
            out[i] = (byte) Integer.parseInt(text.substring(index, index + 2), 16);
        }
        return out;
    }
}
