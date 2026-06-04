package com.marcosmachorro.techtest.petsapi.common.exception;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler globalExceptionHandler = new GlobalExceptionHandler();

    @Test
    void handlePetNotFoundExceptionReturnsNotFoundResponse() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/pets/999");
        PetNotFoundException exception = new PetNotFoundException("Pet not found");

        ResponseEntity<ErrorResponseDto> response =
                globalExceptionHandler.handlePetNotFoundException(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(response.getBody().getMessage()).isEqualTo("Pet not found");
        assertThat(response.getBody().getPath()).isEqualTo("/pets/999");
    }

    @Test
    void handleExternalServiceExceptionReturnsBadGatewayResponse() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/pets");
        ExternalServiceException exception = new ExternalServiceException("Petstore unavailable");

        ResponseEntity<ErrorResponseDto> response =
                globalExceptionHandler.handleExternalServiceException(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(HttpStatus.BAD_GATEWAY.value());
        assertThat(response.getBody().getMessage()).isEqualTo("Petstore unavailable");
        assertThat(response.getBody().getPath()).isEqualTo("/pets");
    }

    @Test
    void handleUnexpectedExceptionDoesNotExposeInternalMessage() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/pets");
        RuntimeException exception = new RuntimeException("Sensitive internal detail");

        ResponseEntity<ErrorResponseDto> response =
                globalExceptionHandler.handleUnexpectedException(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Unexpected internal server error");
        assertThat(response.getBody().getPath()).isEqualTo("/pets");
    }

    @Test
    void handleConstraintViolationExceptionReturnsBadRequestResponse() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/pets/0");
        ConstraintViolationException exception = new ConstraintViolationException("petId must be positive", null);

        ResponseEntity<ErrorResponseDto> response =
                globalExceptionHandler.handleConstraintViolationException(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(response.getBody().getMessage()).isEqualTo("petId must be positive");
        assertThat(response.getBody().getPath()).isEqualTo("/pets/0");
    }
}
