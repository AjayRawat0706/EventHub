package com.eventhub.notification.controller;

import com.eventhub.notification.dto.NotificationResponse;
import com.eventhub.notification.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
	private final NotificationService notificationService;

	public NotificationController(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@GetMapping("/{notificationId}")
	public NotificationResponse get(@PathVariable Long notificationId) {
		return notificationService.get(notificationId);
	}

	@GetMapping("/user/{userId}")
	public List<NotificationResponse> byUser(@PathVariable Long userId) {
		return notificationService.byUser(userId);
	}
}
