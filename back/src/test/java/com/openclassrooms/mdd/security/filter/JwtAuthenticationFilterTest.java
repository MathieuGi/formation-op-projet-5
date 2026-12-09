package com.openclassrooms.mdd.security.filter;

import com.openclassrooms.mdd.security.config.JwtService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@Tag("JwtAuthenticationFilterTest")
@DisplayName("Jwt Authentication filter")
@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {
    private static final String USERNAME = "user@example.com";
    private static final byte[] SECRET_BYTES = "test-jwt-secret-key-at-least-32-bytes".getBytes();
    private static final String SECRET_BASE64 = Base64.getEncoder().encodeToString(SECRET_BYTES);
    private static final SecretKey SIGNING_KEY = Keys.hmacShaKeyFor(SECRET_BYTES);

    @Spy
    private JwtService jwtService = new JwtService();

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    private UserDetails userDetails;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();

        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET_BASE64);

        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Request without a token should continue without authenticating")
    void withoutTokenContinuesToNextFilterWithoutAuthenticating() throws Exception {

        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(userDetailsService);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("Valid token should create authentication in the security context")
    void validTokenCreatesAuthenticationAndStoresItInSecurityContext() throws Exception {
        request.addHeader("Authorization", "Bearer " + createToken(USERNAME, new Date(System.currentTimeMillis() + 60_000), SIGNING_KEY));

        userDetails = User.withUsername(USERNAME)
                .password("password")
                .build();
        when(userDetailsService.loadUserByUsername(USERNAME)).thenReturn(userDetails);

        filter.doFilter(request, response, filterChain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication)
                .isNotNull()
                .returns(true, Authentication::isAuthenticated)
                .extracting(Authentication::getPrincipal)
                .isEqualTo(userDetails);
        verify(userDetailsService).loadUserByUsername(USERNAME);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Expired token should return unauthorized with a token-expired message")
    void expiredTokenReturnsUnauthorizedWithTokenExpiredMessage() throws Exception {
        request.addHeader("Authorization", "Bearer " + createToken(USERNAME, new Date(System.currentTimeMillis() - 60_000), SIGNING_KEY));

        filter.doFilter(request, response, filterChain);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString()).contains("Token expired");
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(userDetailsService, never()).loadUserByUsername(USERNAME);
        verifyNoInteractions(filterChain);
    }

    @Test
    @DisplayName("Invalid token should return unauthorized with an invalid-token message")
    void invalidTokenReturnsUnauthorizedWithInvalidTokenMessage() throws Exception {
        SecretKey wrongKey = Keys.hmacShaKeyFor("other-jwt-secret-key-at-least-32-bytes".getBytes());
        request.addHeader("Authorization", "Bearer " + createToken(USERNAME, new Date(System.currentTimeMillis() + 60_000), wrongKey));

        filter.doFilter(request, response, filterChain);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString()).contains("Invalid token");
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(userDetailsService, never()).loadUserByUsername(USERNAME);
        verifyNoInteractions(filterChain);
    }

    private String createToken(String subject, Date expiration, SecretKey signingKey) {
        return Jwts.builder()
                .subject(subject)
                .issuedAt(new Date())
                .expiration(expiration)
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }
}
