package com.eventhub.auth.controller;

import com.eventhub.auth.dto.AuthResponse;
import com.eventhub.auth.dto.LoginRequest;
import com.eventhub.auth.dto.RegisterRequest;
import com.eventhub.auth.dto.TokenValidationResponse;
import com.eventhub.auth.service.AuthService;
import com.eventhub.auth.service.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final AuthService authService;
	private final JwtService jwtService;

	@Value("${app.cookie.secure}")
	private boolean secureCookie;

	@Value("${app.cookie.same-site}")
	private String sameSite;

	public AuthController(AuthService authService, JwtService jwtService) {
		this.authService = authService;
		this.jwtService = jwtService;
	}

	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request, HttpServletResponse response) {
		AuthResponse user = authService.register(request);
		addAuthCookies(response, user);
		return ResponseEntity.status(HttpStatus.CREATED).body(user);
	}

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request, HttpServletResponse response) {
		AuthResponse user = authService.login(request);
		addAuthCookies(response, user);
		return ResponseEntity.ok(user);
	}

	@PostMapping("/refresh")
	public ResponseEntity<Void> refresh(@CookieValue(name = "refresh_token", required = false) String refreshToken,
										HttpServletResponse response) {
		if (refreshToken == null || !jwtService.validateToken(refreshToken)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		AuthResponse user = authService.getUser(jwtService.extractUserId(refreshToken));
		addAuthCookies(response, user);
		return ResponseEntity.ok().build();
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(HttpServletResponse response) {
		addCookie(response, "access_token", "", 0);
		addCookie(response, "refresh_token", "", 0);
		return ResponseEntity.ok().build();
	}

	@GetMapping("/validate")
	public TokenValidationResponse validate(@RequestParam String token) {
		return authService.validate(token);
	}

	private void addAuthCookies(HttpServletResponse response, AuthResponse user) {
		String role = user.getRoles().isEmpty() ? "USER" : user.getRoles().get(0);
		addCookie(response, "access_token", jwtService.generateToken(user.getUserId(), role), 60 * 60);
		addCookie(response, "refresh_token", jwtService.generateRefreshToken(user.getUserId()), 60 * 60 * 24 * 7);
	}

	private void addCookie(HttpServletResponse response, String name, String value, int maxAge) {
		ResponseCookie cookie = ResponseCookie.from(name, value)
				.httpOnly(true)
				.secure(secureCookie)
				.sameSite(sameSite)
				.path("/")
				.maxAge(Duration.ofSeconds(maxAge))
				.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}
}
