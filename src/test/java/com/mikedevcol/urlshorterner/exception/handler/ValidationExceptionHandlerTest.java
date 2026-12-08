package com.mikedevcol.urlshorterner.exception.handler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.mikedevcol.urlshorterner.dtos.ApiError;

class ValidationExceptionHandlerTest {

  private final ValidationExceptionHandler handler = new ValidationExceptionHandler();

  @Test
  void shouldReturnBadRequestForInvalidRegistrationFields() {
    MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
    BindingResult bindingResult = mock(BindingResult.class);

    when(bindingResult.getFieldErrors()).thenReturn(List.of(
        new FieldError(
            "userRequest",
            "email",
            "must be a valid email address"),
        new FieldError(
            "userRequest",
            "password",
            "must not be blank")));

    when(exception.getBindingResult()).thenReturn(bindingResult);

    var response = handler.handleValidation(exception);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertNotNull(response.getBody());

    ApiError body = response.getBody();
    assertEquals(HttpStatus.BAD_REQUEST.value(), body.status());
    assertEquals(HttpStatus.BAD_REQUEST.getReasonPhrase(), body.error());
    assertEquals(
        "email: must be a valid email address, password: must not be blank",
        body.message());
    assertNotNull(body.timestamp());
  }

  @Test
  void shouldReturnEmptyMessageWhenThereAreNoFieldErrors() {
    MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
    BindingResult bindingResult = mock(BindingResult.class);

    when(bindingResult.getFieldErrors()).thenReturn(List.of());
    when(exception.getBindingResult()).thenReturn(bindingResult);

    var response = handler.handleValidation(exception);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals("", response.getBody().message());
  }
}
