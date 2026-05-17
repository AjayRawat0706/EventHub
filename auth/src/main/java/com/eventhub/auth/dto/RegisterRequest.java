package com.eventhub.auth.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
public class RegisterRequest {
	private String name;
	private String email;
	private String password;
	private Set<String> roles;
}
