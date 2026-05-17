package com.eventhub.gateway;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Set;

@Component
public class JwtGatewayFilter implements GlobalFilter {
	private final JwtService jwtService;

	public JwtGatewayFilter(JwtService jwtService) {
		this.jwtService = jwtService;
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		ServerHttpRequest request = exchange.getRequest();
		String path = request.getURI().getPath();

		if (isPublicRoute(path, request.getMethod())) {
			return chain.filter(exchange);
		}

		String token = extractToken(request);
		if (token == null || !jwtService.validateToken(token)) {
			exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
			return exchange.getResponse().setComplete();
		}

		Long userId = jwtService.extractUserId(token);
		String role = jwtService.extractRole(token).toUpperCase();

		if (!isAuthorized(path, request.getMethod(), role)) {
			exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
			return exchange.getResponse().setComplete();
		}

		ServerHttpRequest modifiedRequest = request.mutate()
				.header("X-User-Id", userId.toString())
				.header("X-User-Role", "ROLE_" + role)
				.build();

		return chain.filter(exchange.mutate().request(modifiedRequest).build());
	}

	private boolean isPublicRoute(String path, HttpMethod method) {
		return path.startsWith("/api/auth/login")
				|| path.startsWith("/api/auth/register")
				|| path.startsWith("/api/auth/refresh")
				|| path.startsWith("/api/auth/validate")
				|| (HttpMethod.GET.equals(method) && path.startsWith("/api/events"));
	}

	private boolean isAuthorized(String path, HttpMethod method, String role) {
		if (path.startsWith("/api/events") && Set.of("ADMIN", "ORGANIZER").contains(role)) {
			return true;
		}
		if (path.startsWith("/api/bookings")) {
			return Set.of("USER", "ADMIN").contains(role);
		}
		if (path.startsWith("/api/payments")) {
			return Set.of("USER", "ADMIN").contains(role);
		}
		if (path.startsWith("/api/notifications")) {
			return Set.of("USER", "ADMIN").contains(role);
		}
		if (path.startsWith("/api/auth/logout")) {
			return true;
		}
		return false;
	}

	private String extractToken(ServerHttpRequest request) {
		HttpCookie cookie = request.getCookies().getFirst("access_token");
		return cookie != null ? cookie.getValue() : null;
	}
}
