package com.example.movie_web.service;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class EncryptionService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH_BYTES = 12;
    private static final int GCM_TAG_LENGTH_BITS = 128;

    /*
     * AES-128 key must be exactly 16 characters.
     * For this course project this is acceptable, but real systems should load it
     * from an environment variable or secret manager.
     */
    private static final String SECRET_KEY = "1234567890123456";

    public String encrypt(String plainText) {
        if (plainText == null || plainText.trim().isEmpty()) {
            throw new IllegalArgumentException("Value to encrypt cannot be empty");
        }

        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(
                    SECRET_KEY.getBytes(StandardCharsets.UTF_8),
                    "AES"
            );

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    keySpec,
                    new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
            );

            byte[] encryptedBytes = cipher.doFinal(
                    plainText.trim().getBytes(StandardCharsets.UTF_8)
            );

            byte[] combined = new byte[iv.length + encryptedBytes.length];

            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encryptedBytes, 0, combined, iv.length, encryptedBytes.length);

            return Base64.getEncoder().encodeToString(combined);

        } catch (Exception e) {
            throw new RuntimeException("Failed to encrypt credit card number", e);
        }
    }

    public String decrypt(String encryptedValue) {
        if (encryptedValue == null || encryptedValue.trim().isEmpty()) {
            throw new IllegalArgumentException("Value to decrypt cannot be empty");
        }

        try {
            byte[] decoded = Base64.getDecoder().decode(encryptedValue.trim());

            if (decoded.length <= IV_LENGTH_BYTES) {
                throw new IllegalArgumentException("Encrypted value is too short");
            }

            byte[] iv = new byte[IV_LENGTH_BYTES];
            byte[] encryptedBytes = new byte[decoded.length - IV_LENGTH_BYTES];

            System.arraycopy(decoded, 0, iv, 0, IV_LENGTH_BYTES);
            System.arraycopy(decoded, IV_LENGTH_BYTES, encryptedBytes, 0, encryptedBytes.length);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(
                    SECRET_KEY.getBytes(StandardCharsets.UTF_8),
                    "AES"
            );

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    keySpec,
                    new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
            );

            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

            return new String(decryptedBytes, StandardCharsets.UTF_8);

        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt credit card number", e);
        }
    }

    /*
     * Safe helper for checkout/search logic.
     * Returns null instead of crashing when old/plain-text DB rows exist.
     */
    public String tryDecrypt(String encryptedValue) {
        try {
            return decrypt(encryptedValue);
        } catch (RuntimeException ex) {
            return null;
        }
    }
}