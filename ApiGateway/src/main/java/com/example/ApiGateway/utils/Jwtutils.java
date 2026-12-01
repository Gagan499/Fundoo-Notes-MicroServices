// package com.example.ApiGateway.utils;

// import java.nio.charset.StandardCharsets;
// import java.util.Date;
// import javax.crypto.SecretKey;
// import io.jsonwebtoken.Claims;
// import io.jsonwebtoken.JwtException;
// import io.jsonwebtoken.Jwts;
// import io.jsonwebtoken.security.Keys;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.stereotype.Component;

// @Component
// public class Jwtutils {

//     @Value("${jwt.secret}")
//     private String secretKey;

//     @Value("${jwt.expiration}")
//     private long tokenLifetimeMillis;

//     public String generateToken(String email, Long userId) {
//         return Jwts.builder()
//                 .subject(email)
//                 .claim("user_id", userId)
//                 .claim("token_type", "access")
//                 .issuedAt(new Date())
//                 .expiration(new Date(System.currentTimeMillis() + tokenLifetimeMillis))
//                 .signWith(getSecretKey())
//                 .compact();
//     }

//     public boolean validateToken(String token) {
//         try {
//             return "access".equals(parseClaims(token).get("token_type", String.class));
//         } catch (JwtException | IllegalArgumentException exception) {
//             return false;
//         }
//     }

//     public String extractEmail(String token) {
//         return parseClaims(token).getSubject();
//     }

//     private Claims parseClaims(String token) {
//         return Jwts.parser()
//                 .verifyWith(getSecretKey())
//                 .build()
//                 .parseSignedClaims(token)
//                 .getPayload();
//     }

//     private SecretKey getSecretKey() {
//         byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
//         return Keys.hmacShaKeyFor(keyBytes);
//     }
// }

package com.example.ApiGateway.utils;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Jwtutils {

    @Value("${jwt.secret}")
    private String secretKey;

    public boolean validateToken(String token) {

        try {
            Claims claims = parseClaims(token);
            String email = claims.getSubject();
            String tokenType = claims.get("token_type", String.class);
            return email != null
                    && !email.isBlank()
                    && "access".equals(tokenType);
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSecretKey() {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
