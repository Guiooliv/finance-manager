package br.com.guilherme.financemanager.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.time.ZoneId;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ErrorResponse> handleApplicationException(
            ApplicationException exception,
            HttpServletRequest request) {

        HttpStatus status = exception.getStatus();

        ErrorResponse errorResponse = ErrorResponse.builder()
                .message(exception.getMessage())
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now(ZoneId.of("America/Fortaleza")))
                .status(status.value())
                .error(status.getReasonPhrase())
                .build();

        return ResponseEntity
                .status(status)
                .body(errorResponse);
    }
}
