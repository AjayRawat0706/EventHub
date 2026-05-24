package com.eventhub.event.config;

import com.eventhub.event.security.HeaderAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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
						.requestMatchers(HttpMethod.GET, "/api/events/**").permitAll()
						.requestMatchers("/api/events/*/seats/**").hasAnyRole("USER", "ADMIN", "ORGANIZER")
						.requestMatchers("/api/events/**").hasAnyRole("ADMIN", "ORGANIZER")
						.anyRequest().authenticated())
				.addFilterBefore(headerAuthFilter, UsernamePasswordAuthenticationFilter.class)
				.build();
	}
}
