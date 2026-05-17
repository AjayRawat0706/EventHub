package com.eventhub.notification.mapper;

import com.eventhub.notification.dto.NotificationResponse;
import com.eventhub.notification.model.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

	public NotificationResponse toResponse(Notification notification) {
		return new NotificationResponse(notification.getId(), notification.getBookingId(), notification.getUserId(),
				notification.getEventId(), notification.getMessage(), notification.getQrCode(), notification.getCreatedAt());
	}
}
