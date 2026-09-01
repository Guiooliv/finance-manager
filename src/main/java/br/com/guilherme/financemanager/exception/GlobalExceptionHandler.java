package br.com.guilherme.financemanager.exception;

import br.com.guilherme.financemanager.exception.usuario.EmailAlreadyExistsException;
import br.com.guilherme.financemanager.exception.usuario.UserNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.time.ZoneId;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException exception, HttpServletRequest request) {

        ErrorResponse errorResponse = ErrorResponse.builder()
                .message(exception.getMessage())
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now(ZoneId.of("America/Fortaleza")))
                .status(HttpStatus.NOT_FOUND.value())
                .error(HttpStatus.NOT_FOUND.getReasonPhrase())
                .build();

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorResponse);
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailAlreadyExists(EmailAlreadyExistsException exception, HttpServletRequest request) {

        ErrorResponse errorResponse = ErrorResponse.builder()
                .message(exception.getMessage())
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now(ZoneId.of("America/Fortaleza")))
                .status(HttpStatus.CONFLICT.value())
                .error(HttpStatus.CONFLICT.getReasonPhrase())
                .build();

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(errorResponse);
    }


}
