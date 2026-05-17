package com.eventhub.notification.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiError {
	private int status;
	private String error;
	private String message;
	private Instant timestamp;
}
