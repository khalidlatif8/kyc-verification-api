package com.khalidlatif.kyc.exception;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiExceptions.NotFound.class)
    ResponseEntity<Map<String, Object>> notFound(ApiExceptions.NotFound e) { return body(HttpStatus.NOT_FOUND, e.getMessage()); }
    @ExceptionHandler({ApiExceptions.Conflict.class, ApiExceptions.IllegalTransition.class})
    ResponseEntity<Map<String, Object>> conflict(RuntimeException e) { return body(HttpStatus.CONFLICT, e.getMessage()); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
            .map(f -> f.getField() + ": " + f.getDefaultMessage()).collect(Collectors.joining("; "));
        return body(HttpStatus.BAD_REQUEST, msg);
    }
    private ResponseEntity<Map<String, Object>> body(HttpStatus s, String msg) {
        return ResponseEntity.status(s).body(Map.of(
            "timestamp", Instant.now().toString(), "status", s.value(),
            "error", s.getReasonPhrase(), "message", msg));
    }
}
