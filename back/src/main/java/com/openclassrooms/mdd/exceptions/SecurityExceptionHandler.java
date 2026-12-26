package com.openclassrooms.mdd.exceptions;

import com.openclassrooms.mdd.dto.responses.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class SecurityExceptionHandler {
    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse badCredentialsHandler(BadCredentialsException e) {
        log.warn("Authentication failed because of invalid credentials");
        return new ErrorResponse(
                "INVALID_CREDENTIALS",
                "Email ou mot de passe incorrect"
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse authenticationHandler(AuthenticationException e) {
        log.warn("Authentication failed");
        return new ErrorResponse(
                "AUTHENTICATION_ERROR",
                "Authentication failed"
        );
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse usernameNotFoundHandler(UsernameNotFoundException e) {
        log.warn("Authentication failed because the user was not found");
        return new ErrorResponse(
                "AUTHENTICATION_ERROR",
                "Authentication failed"
        );
    }
}
