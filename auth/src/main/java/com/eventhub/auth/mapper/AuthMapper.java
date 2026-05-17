package com.eventhub.auth.mapper;

import com.eventhub.auth.dto.AuthResponse;
import com.eventhub.auth.model.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuthMapper {

	public AuthResponse toResponse(User user) {
		List<String> roles = user.getRoles().stream()
				.map(role -> role.getName())
				.sorted()
				.toList();
		return new AuthResponse(user.getId(), user.getName(), user.getEmail(), roles);
	}
}
