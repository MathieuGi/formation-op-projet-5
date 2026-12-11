package com.openclassrooms.mdd.exceptions;

import com.openclassrooms.mdd.dto.responses.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityExceptionHandlerTest {
    @Test
    void badCredentials_shouldReturnStandardErrorResponse() {
        SecurityExceptionHandler handler = new SecurityExceptionHandler();

        ErrorResponse response = handler.badCredentialsHandler(new BadCredentialsException("Invalid credentials"));

        assertThat(response.getCode()).isEqualTo("INVALID_CREDENTIALS");
        assertThat(response.getMessage()).isEqualTo("Email ou mot de passe incorrect");
    }
}
