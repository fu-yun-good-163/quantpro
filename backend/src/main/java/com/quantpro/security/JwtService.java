package com.quantpro.security;

import com.quantpro.config.QuantProProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Date;

/**
 * JWT 签发与解析：subject 存用户 {@code uid}；签名密钥由配置经 SHA-256 派生为 HMAC 长度。
 */
@Service
@RequiredArgsConstructor
public class JwtService {

    /** 读取 JWT 密钥与过期时间等。 */
    private final QuantProProperties properties;

    /** 为用户 uid 签发 Access Token。 */
    public String createToken(String userUid) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(properties.getJwt().getExpireMinutes() * 60);
        return Jwts.builder()
                .setSubject(userUid)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(signingKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /** 解析合法 token 返回 subject（uid）；非法或过期返回 {@code null}。 */
    public String parseSubject(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(signingKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getSubject();
        } catch (Exception e) {
            return null;
        }
    }

    /** 由配置的 secret 派生 HMAC-SHA256 所需长度的 {@link SecretKey}。 */
    private SecretKey signingKey() {
        byte[] keyBytes;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            keyBytes = digest.digest(properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
