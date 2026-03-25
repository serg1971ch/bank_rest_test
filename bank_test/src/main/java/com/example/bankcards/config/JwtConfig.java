package com.example.bankcards.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class JwtConfig {

    @Value("${jwt.public-key}")
    private String publicKeyPem;

    @Bean
    public JwtDecoder customJwtDecoder() {
        try {
            return NimbusJwtDecoder.withPublicKey(loadPublicKey())
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при создании JwtDecoder: " + e.getMessage(), e);
        }
    }

    private RSAPublicKey loadPublicKey() {
        try {
            String cleanedKey = cleanAndValidateKey(publicKeyPem);

            // Добавляем логирование для отладки
            System.out.println("Исходный ключ: " + publicKeyPem);
            System.out.println("Очищенный ключ: " + cleanedKey);
            System.out.println("Длина ключа: " + cleanedKey.length());

            byte[] decodedBytes = Base64.getDecoder().decode(cleanedKey);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return (RSAPublicKey) keyFactory.generatePublic(new X509EncodedKeySpec(decodedBytes));
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при чтении публичного ключа: " + e.getMessage(), e);
        }
    }

    private String cleanAndValidateKey(String publicKey) {
        // Удаляем заголовки и лишние символы
        String cleaned = publicKey
                .replaceAll("-----BEGIN PUBLIC KEY-----", "")
                .replaceAll("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "")
                .replaceAll("\\.", "");

        // Добавляем символы заполнения
        while (cleaned.length() % 4 != 0) {
            cleaned += "=";
        }

        // Валидация
        if (!isValidBase64(cleaned)) {
            throw new IllegalArgumentException("Некорректный формат Base64");
        }

        return cleaned;
    }

    private boolean isValidBase64(String base64) {
        try {
            // Проверяем длину
            if (base64.length() % 4 != 0) {
                return false;
            }

            // Проверяем допустимые символы
            if (!base64.matches("[A-Za-z0-9+/=]*")) {
                return false;
            }

            Base64.getDecoder().decode(base64);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
