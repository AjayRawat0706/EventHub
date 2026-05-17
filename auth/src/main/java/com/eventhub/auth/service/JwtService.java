package com.eventhub.auth.service;

import com.eventhub.auth.dto.TokenValidationResponse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {
	private final SecretKey key;
	private final long expirationMinutes;
	private final long refreshExpirationDays;

	public JwtService(@Value("${app.jwt.secret}") String secret,
					  @Value("${app.jwt.expiration-minutes}") long expirationMinutes,
					  @Value("${app.jwt.refresh-expiration-days}") long refreshExpirationDays) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes());
		this.expirationMinutes = expirationMinutes;
		this.refreshExpirationDays = refreshExpirationDays;
	}

	public String generateToken(Long userId, String role) {
		return Jwts.builder()
				.subject(userId.toString())
				.claim("role", role)
				.issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + expirationMinutes * 60 * 1000))
				.signWith(key)
				.compact();
	}

	public String generateRefreshToken(Long userId) {
		return Jwts.builder()
				.subject(userId.toString())
				.issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + refreshExpirationDays * 24 * 60 * 60 * 1000))
				.signWith(key)
				.compact();
	}

	public Long extractUserId(String token) {
		return Long.valueOf(extractAllClaims(token).getSubject());
	}

	public String extractRole(String token) {
		return extractAllClaims(token).get("role", String.class);
	}

	public boolean validateToken(String token) {
		try {
			extractAllClaims(token);
			return true;
		} catch (Exception ex) {
			return false;
		}
	}

	public TokenValidationResponse validate(String token) {
		if (!validateToken(token)) {
			return new TokenValidationResponse(false, null, null, List.of(), "invalid token");
		}
		Claims claims = extractAllClaims(token);
		String role = claims.get("role", String.class);
		return new TokenValidationResponse(true, Long.valueOf(claims.getSubject()), null, List.of(role), null);
	}

	private Claims extractAllClaims(String token) {
		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}
}
