package com.openclassrooms.mdd.security.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

/**
 * Generates and validates JWT tokens used for authentication.
 * Tokens are signed with an HMAC-SHA256 key configured by the application.
 */
@Component
public class JwtService {
    @Value("${app.jwt.secret}")
    private String secretKey;

    @Value("${app.jwt.expiration:86400000}")
    private Long jwtExpiration;

    /**
     * Generates a JWT token whose subject is the user's username.
     *
     * @param userDetails user to include in the token
     * @return the signed JWT token
     */
    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    public String extractUsername(String jwt) {
        return extractClaim(jwt, Claims::getSubject);
    }

    /**
     * Checks that the token belongs to the expected user and has not expired.
     *
     * @param jwt JWT token to validate
     * @param userDetails user expected to own the token
     * @return {@code true} if the token is valid; {@code false} otherwise
     */
    public boolean isValidToken(String jwt, UserDetails userDetails) {
        final String username = extractUsername(jwt);

        return username != null
                && username.equals(userDetails.getUsername())
                && !isExpiredToken(jwt);
    }

    public <T> T extractClaim(java.lang.String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private boolean isExpiredToken(String jwt) {
        return extractClaim(jwt, Claims::getExpiration).before(new Date());
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);

        return Keys.hmacShaKeyFor(keyBytes);
    }
}
