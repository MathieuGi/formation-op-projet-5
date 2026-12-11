package com.openclassrooms.mdd.exceptions;

import com.openclassrooms.mdd.dto.responses.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class SecurityExceptionHandler {
    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse badCredentialsHandler(BadCredentialsException e) {
        return new ErrorResponse(
                "INVALID_CREDENTIALS",
                "Email ou mot de passe incorrect"
        );
    }
}
