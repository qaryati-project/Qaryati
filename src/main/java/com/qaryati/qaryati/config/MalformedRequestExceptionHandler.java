package com.qaryati.qaryati.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Malformed JSON or an invalid field value (for example an unknown enum
 * constant) is a client error. Without this handler Spring forwards the
 * failure to /error, which Spring Security blocks, so the client received a
 * misleading 401 instead of 400. Uses the same {"error": "..."} body as the
 * other handlers.
 */
@RestControllerAdvice
public class MalformedRequestExceptionHandler {

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleMalformedBody(
            HttpMessageNotReadableException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error",
                        "Malformed request body or invalid field value"));
    }
}