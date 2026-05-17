package com.eventhub.payment.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ApiError> handle(ResponseStatusException exception) {
		ApiError error = new ApiError(exception.getStatusCode().value(), exception.getStatusCode().toString(),
				exception.getReason(), Instant.now());
		return ResponseEntity.status(exception.getStatusCode()).body(error);
	}

	@ExceptionHandler(HttpStatusCodeException.class)
	public ResponseEntity<ApiError> handleClientError(HttpStatusCodeException exception) {
		ApiError error = new ApiError(exception.getStatusCode().value(), exception.getStatusText(),
				exception.getResponseBodyAsString(), Instant.now());
		return ResponseEntity.status(exception.getStatusCode()).body(error);
	}
}
