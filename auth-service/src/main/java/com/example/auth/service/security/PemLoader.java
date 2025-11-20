package com.example.auth.service.security;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public final class PemLoader {
    private PemLoader() {}

    private static String cleanBody(String pem, String begin, String end) {
        return pem.replace("\uFEFF", "")
                .replace(begin, "")
                .replace(end, "")
                .replaceAll("\\s", "");
    }

    private static String padBase64(String body) {
        int lenMod = body.length() % 4;
        if (lenMod == 1) throw new IllegalArgumentException("Malformed Base64 length");
        int pad = (4 - lenMod) % 4;
        return body + "=".repeat(pad);
    }

    public static PrivateKey loadPrivate(Path p) {
        try {
            String pem = Files.readString(p);
            String body = cleanBody(pem, "-----BEGIN PRIVATE KEY-----", "-----END PRIVATE KEY-----");
            body = padBase64(body);
            byte[] der = Base64.getDecoder().decode(body);
            return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
        } catch (Exception e) {
            throw new IllegalStateException("Private key load failed for file: " + p.toAbsolutePath(), e);
        }
    }

    // Bir .pem dosya yolundan Java'nın anlayacağı bir PublicKey (Genel Anahtar) nesnesi oluşturur.
    public static PublicKey loadPublic(Path p) {
        try {
            String pem = Files.readString(p);
            String body = cleanBody(pem, "-----BEGIN PUBLIC KEY-----", "-----END PUBLIC KEY-----");
            body = padBase64(body);
            byte[] der = Base64.getDecoder().decode(body);
            return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
        } catch (Exception e) {
            throw new IllegalStateException("Public key load failed for file: " + p.toAbsolutePath(), e);
        }
    }
}