package com.eventhub.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenValidationResponse {
	private boolean valid;
	private Long userId;
	private String email;
	private List<String> roles;
	private String reason;
}
