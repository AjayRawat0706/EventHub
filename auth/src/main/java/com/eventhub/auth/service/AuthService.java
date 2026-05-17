package com.eventhub.auth.service;

import com.eventhub.auth.dto.AuthResponse;
import com.eventhub.auth.dto.LoginRequest;
import com.eventhub.auth.dto.RegisterRequest;
import com.eventhub.auth.dto.TokenValidationResponse;
import com.eventhub.auth.mapper.AuthMapper;
import com.eventhub.auth.model.Role;
import com.eventhub.auth.model.User;
import com.eventhub.auth.repository.RoleRepository;
import com.eventhub.auth.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final JwtService jwtService;
	private final PasswordEncoder passwordEncoder;
	private final AuthMapper authMapper;

	public AuthService(UserRepository userRepository, RoleRepository roleRepository, JwtService jwtService,
					   PasswordEncoder passwordEncoder, AuthMapper authMapper) {
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.jwtService = jwtService;
		this.passwordEncoder = passwordEncoder;
		this.authMapper = authMapper;
	}

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		if (request.getEmail() == null || request.getPassword() == null || request.getName() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name, email and password are required");
		}
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "email already registered");
		}
		Set<Role> roles = request.getRoles() == null || request.getRoles().isEmpty()
				? Set.of(resolveRole("USER"))
				: request.getRoles().stream().map(this::resolveRole).collect(Collectors.toSet());
		User user = userRepository.save(new User(request.getName(), request.getEmail(), passwordEncoder.encode(request.getPassword()), roles));
		return authMapper.toResponse(user);
	}

	@Transactional(readOnly = true)
	public AuthResponse login(LoginRequest request) {
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid credentials"));
		if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid credentials");
		}
		return authMapper.toResponse(user);
	}

	public TokenValidationResponse validate(String token) {
		return jwtService.validate(token);
	}

	@Transactional(readOnly = true)
	public AuthResponse getUser(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found"));
		return authMapper.toResponse(user);
	}

	private Role resolveRole(String name) {
		String normalized = name == null ? "USER" : name.trim().toUpperCase(Locale.ROOT);
		return roleRepository.findByName(normalized).orElseGet(() -> roleRepository.save(new Role(normalized)));
	}
}
