package com.eventhub.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
	private Long notificationId;
	private Long bookingId;
	private Long userId;
	private Long eventId;
	private String message;
	private String qrCode;
	private Instant createdAt;
}
