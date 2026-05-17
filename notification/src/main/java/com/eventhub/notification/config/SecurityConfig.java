package com.eventhub.notification.config;

import com.eventhub.notification.security.HeaderAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
	private final HeaderAuthFilter headerAuthFilter;

	public SecurityConfig(HeaderAuthFilter headerAuthFilter) {
		this.headerAuthFilter = headerAuthFilter;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http.csrf(csrf -> csrf.disable())
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/api/notifications/**").hasAnyRole("USER", "ADMIN")
						.anyRequest().authenticated())
				.addFilterBefore(headerAuthFilter, UsernamePasswordAuthenticationFilter.class)
				.build();
	}
}
