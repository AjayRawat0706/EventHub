package com.eventhub.notification.service;

import com.eventhub.notification.dto.BookingConfirmedEvent;
import com.eventhub.notification.dto.BookingItemResponse;
import com.eventhub.notification.dto.NotificationResponse;
import com.eventhub.notification.mapper.NotificationMapper;
import com.eventhub.notification.model.Notification;
import com.eventhub.notification.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Service
public class NotificationService {
	private final NotificationRepository notificationRepository;
	private final NotificationMapper notificationMapper;
	private final String topic;

	public NotificationService(NotificationRepository notificationRepository, NotificationMapper notificationMapper,
							   @Value("${app.kafka.booking-confirmed-topic}") String topic) {
		this.notificationRepository = notificationRepository;
		this.notificationMapper = notificationMapper;
		this.topic = topic;
	}

	@KafkaListener(topics = "${app.kafka.booking-confirmed-topic}")
	@Transactional
	public void consume(BookingConfirmedEvent event) {
		String seatNumbers = event.getSeats().stream().map(BookingItemResponse::getSeatNumber).toList().toString();
		String qrPayload = "EVENTHUB|booking=" + event.getBookingId()
				+ "|user=" + event.getUserId()
				+ "|event=" + event.getEventId()
				+ "|seats=" + seatNumbers;
		String qrCode = Base64.getEncoder().encodeToString(qrPayload.getBytes(StandardCharsets.UTF_8));
		String message = "Booking confirmed for event " + event.getEventId()
				+ ". Seats: " + seatNumbers
				+ ". QR ticket: " + qrCode;
		notificationRepository.save(new Notification(event.getBookingId(), event.getUserId(), event.getEventId(), message, qrCode));
		System.out.println("Notification consumed from " + topic + ": " + message);
	}

	@Transactional(readOnly = true)
	public NotificationResponse get(Long notificationId) {
		return notificationRepository.findById(notificationId).map(notificationMapper::toResponse)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "notification not found"));
	}

	@Transactional(readOnly = true)
	public List<NotificationResponse> byUser(Long userId) {
		return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
				.map(notificationMapper::toResponse)
				.toList();
	}
}
