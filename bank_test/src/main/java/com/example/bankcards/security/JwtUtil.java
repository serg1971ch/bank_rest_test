package com.example.bankcards.security;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class JwtUtil {

    private final SecretKey secretKey;
    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    public JwtUtil() {
        // Генерируем ключ для HS512 (512 бит = 64 байта)
        this.secretKey = Jwts.SIG.HS512.key().build();
        logger.info("JWT secret key initialized with size: {} bits", secretKey.getEncoded().length * 8);
    }

    // Извлекает username (subject) из токена
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Проверяет валидность токена: username совпадает и токен не истёк
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    // Извлекает authorities (роли) из токена
    @SuppressWarnings("unchecked")
    public Collection<? extends GrantedAuthority> getAuthorities(String token) {
        return extractClaim(token, claims -> {
            List<String> authorities = claims.get("authorities", List.class);
            return authorities.stream()
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());
        });
    }

    // Вспомогательный метод: извлекает любой claim из токена
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // Вспомогательный метод: парсит все claims токена
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Проверяет, истёк ли токен
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // Извлекает дату истечения срока действия токена
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public Optional<Long> extractUserId(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return Optional.empty();
        }

        String token = authorization.substring(7);
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            Object userIdObj = claims.get("userId");

            if (userIdObj == null) {
                logger.warn("userId claim is null in token");
                return Optional.empty();
            }

            Long userId;
            if (userIdObj instanceof Integer) {
                userId = ((Integer) userIdObj).longValue();
            } else if (userIdObj instanceof Long) {
                userId = (Long) userIdObj;
            } else if (userIdObj instanceof String) {
                try {
                    userId = Long.parseLong((String) userIdObj);
                } catch (NumberFormatException e) {
                    logger.warn("Cannot parse userId string: {}", userIdObj);
                    return Optional.empty();
                }
            } else {
                logger.warn("Unsupported userId type: {}", userIdObj.getClass());
                return Optional.empty();
            }

            logger.info("Successfully extracted userId: {}", userId);
            return Optional.of(userId);
        } catch (Exception e) {
            logger.error("Error extracting userId from token: {}", e.getMessage());
            return Optional.empty();
        }
    }


    /**
     * Генерирует JWT-токен для пользователя
     * @param userDetails пользователь, для которого генерируется токен
     * @return JWT-токен в виде строки
     */
    public String generateToken(CustomUserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Генерирует JWT-токен с дополнительными claims
     * @param extraClaims дополнительные claims для включения в токен
     * @param userDetails пользователь, для которого генерируется токен
     * @return JWT-токен в виде строки
     */
    public String generateToken(
            Map<String, Object> extraClaims,
            CustomUserDetails userDetails) {

        long currentTime = System.currentTimeMillis();
        long validityInMillis = 3600000; // 1 час

        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .claim("authorities",
                        userDetails.getAuthorities().stream()
                                .map(GrantedAuthority::getAuthority)
                                .collect(Collectors.toList()))
                .claim("userId", userDetails.getId()) // добавляем ID пользователя в токен
                .setIssuedAt(new Date(currentTime))
                .setExpiration(new Date(currentTime + validityInMillis))
                .signWith(secretKey)
                .compact();
    }

}
