package com.openclassrooms.mdd.security.config;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {
    private static final String USERNAME = "user@example.com";
    private static final byte[] SECRET_BYTES = "test-jwt-secret-key-at-least-32-bytes".getBytes();
    private static final String SECRET_BASE64 = Base64.getEncoder().encodeToString(SECRET_BYTES);
    private static final SecretKey SIGNING_KEY = Keys.hmacShaKeyFor(SECRET_BYTES);

    @Mock
    private UserDetails userDetails;

    @Mock
    private UserDetails otherUserDetails;

    @InjectMocks
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET_BASE64);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 60_000L);
    }

    @Test
    @DisplayName("Generated token should contain the user's username")
    void generatedTokenContainsTheUserUsername() {
        when(userDetails.getUsername()).thenReturn(USERNAME);
        String token = jwtService.generateToken(userDetails);

        assertThat(jwtService.extractUsername(token)).isEqualTo(USERNAME);
    }

    @Test
    @DisplayName("Valid token should match only the user it was issued for")
    void validTokenMatchesOnlyTheUserItWasIssuedFor() {
        when(userDetails.getUsername()).thenReturn(USERNAME);
        when(otherUserDetails.getUsername()).thenReturn("another@example.com");
        String token = jwtService.generateToken(userDetails);

        assertThat(jwtService.isValidToken(token, userDetails)).isTrue();
        assertThat(jwtService.isValidToken(token, otherUserDetails)).isFalse();
    }

    @Test
    @DisplayName("Token without a username should be rejected")
    void tokenWithoutUsernameIsRejected() {
        String token = createTokenWithoutSubject(new Date(System.currentTimeMillis() + 60_000));

        assertThat(jwtService.isValidToken(token, userDetails)).isFalse();
    }

    @Test
    @DisplayName("Expired token should be rejected")
    void expiredTokenIsRejected() {
        String expiredToken = createToken(new Date(System.currentTimeMillis() - 60_000));

        assertThatThrownBy(() -> jwtService.isValidToken(expiredToken, userDetails))
                .isInstanceOf(ExpiredJwtException.class);
    }

    private String createToken(Date expiration) {
        return Jwts.builder()
                .subject(USERNAME)
                .issuedAt(new Date(System.currentTimeMillis() - 120_000))
                .expiration(expiration)
                .signWith(SIGNING_KEY, Jwts.SIG.HS256)
                .compact();
    }

    private String createTokenWithoutSubject(Date expiration) {
        return Jwts.builder()
                .issuedAt(new Date())
                .expiration(expiration)
                .signWith(SIGNING_KEY, Jwts.SIG.HS256)
                .compact();
    }
}
