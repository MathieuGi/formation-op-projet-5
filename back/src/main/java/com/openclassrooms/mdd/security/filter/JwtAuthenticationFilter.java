package com.openclassrooms.mdd.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.mdd.dto.responses.ErrorResponse;
import com.openclassrooms.mdd.security.config.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    /**
     * Extracts the Bearer token from the Authorization header, validates it,
     * and initializes the Spring Security authentication context for the request.
     * Missing or invalid tokens produce an HTTP 401 response.
     *
     * @param request HTTP request
     * @param response HTTP response
     * @param filterChain remaining filter chain
     * @throws ServletException if servlet processing fails
     * @throws IOException if the response cannot be written
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);

        try {
            final String username = jwtService.extractUsername(jwt);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                final UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if (jwtService.isValidToken(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }

        } catch (ExpiredJwtException e) {
            writeInvalidTokenResponse(response, "Token expired");
            return;
        } catch (JwtException | UsernameNotFoundException e) {
            writeInvalidTokenResponse(response, "Invalid token");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void writeInvalidTokenResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        OBJECT_MAPPER.writeValue(response.getWriter(), new ErrorResponse("INVALID_TOKEN", message));
    }
}
