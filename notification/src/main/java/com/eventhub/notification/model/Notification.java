package com.eventhub.notification.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "notifications")
public class Notification {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long bookingId;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false)
	private Long eventId;

	@Column(nullable = false, length = 2000)
	private String message;

	@Column(nullable = false, length = 2000)
	private String qrCode;

	@Column(nullable = false)
	private Instant createdAt = Instant.now();

	public Notification(Long bookingId, Long userId, Long eventId, String message, String qrCode) {
		this.bookingId = bookingId;
		this.userId = userId;
		this.eventId = eventId;
		this.message = message;
		this.qrCode = qrCode;
	}
}
