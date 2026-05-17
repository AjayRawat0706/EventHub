package com.eventhub.auth.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ApiError> handle(ResponseStatusException exception) {
		ApiError error = new ApiError(
				exception.getStatusCode().value(),
				exception.getStatusCode().toString(),
				exception.getReason(),
				Instant.now());
		return ResponseEntity.status(exception.getStatusCode()).body(error);
	}
}
