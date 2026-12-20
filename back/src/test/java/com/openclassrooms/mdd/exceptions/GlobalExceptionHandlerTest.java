package com.openclassrooms.mdd.exceptions;

import com.openclassrooms.mdd.dto.responses.ErrorResponse;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.web.firewall.RequestRejectedException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void entityExists_shouldReturnConflictErrorResponse() {
        ErrorResponse response = handler.entityExistsHandler(new EntityExistsException("Already exists"));

        assertThat(response.getCode()).isEqualTo("ENTITY_EXISTS");
        assertThat(response.getMessage()).isEqualTo("Already exists");
    }

    @Test
    void requestRejected_shouldReturnBadRequestResponse() {
        var response = handler.requestRejectedHandler(new RequestRejectedException("Rejected request"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getStatusCode()).isEqualTo(400);
        assertThat(response.getBody().getMessage()).isEqualTo("Rejected request");
    }

    @Test
    void badRequest_shouldReturnBadRequestErrorResponse() {
        ErrorResponse response = handler.badRequestHandler(new BadRequestException("BAD_REQUEST_CODE","Invalid " +
                "action"));

        assertThat(response.getCode()).isEqualTo("BAD_REQUEST_CODE");
        assertThat(response.getMessage()).isEqualTo("Invalid action");
    }

    @Test
    void entityNotFound_shouldReturnNotFoundErrorResponse() {
        ErrorResponse response = handler.entityNotFoundHandler(
                new EntityNotFoundException("Post does not exist")
        );

        assertThat(response.getCode()).isEqualTo("ENTITY_NOT_FOUND");
        assertThat(response.getMessage()).isEqualTo("Post does not exist");
    }

    @Test
    void numberFormat_shouldReturnStandardErrorResponse() {
        ErrorResponse response = handler.numberFormatHandler(new NumberFormatException("not a number"));

        assertThat(response.getCode()).isEqualTo("NOT_A_NUMBER");
        assertThat(response.getMessage()).isEqualTo("It should be a number");
    }

    @Test
    void unreadableBody_shouldReturnStandardErrorResponse() {
        ErrorResponse response = handler.unreadableBodyHandler(mock(HttpMessageNotReadableException.class));

        assertThat(response.getCode()).isEqualTo("INVALID_REQUEST_BODY");
        assertThat(response.getMessage()).isEqualTo("Request body invalid");
    }

    static class TestController {
        void validate(Object request) {
        }
    }
}
