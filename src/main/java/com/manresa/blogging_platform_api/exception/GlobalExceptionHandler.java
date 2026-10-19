package com.manresa.blogging_platform_api.exception;

import com.manresa.blogging_platform_api.dto.error.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex) {

        // 1. Armamos nuestro paquete de error usando el mensaje de la excepción original
        ErrorResponse error = ErrorResponse.builder()
                .message(ex.getMessage())
                .status(HttpStatus.BAD_REQUEST.value()) // Código 400
                .time(LocalDateTime.now())
                .build();

        // 2. Lo devolvemos al usuario
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
}