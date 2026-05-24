package com.eventhub.payment.service;

import com.eventhub.payment.dto.BookingConfirmedEvent;
import com.eventhub.payment.dto.BookingResponse;
import com.eventhub.payment.dto.PaymentRequest;
import com.eventhub.payment.dto.PaymentResponse;
import com.eventhub.payment.mapper.PaymentMapper;
import com.eventhub.payment.model.Payment;
import com.eventhub.payment.model.PaymentStatus;
import com.eventhub.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Service
public class PaymentService {
	private final PaymentRepository paymentRepository;
	private final RestTemplate restTemplate;
	private final KafkaTemplate<String, BookingConfirmedEvent> kafkaTemplate;
	private final PaymentMapper paymentMapper;
	private final String bookingBaseUrl;
	private final String bookingConfirmedTopic;

	public PaymentService(PaymentRepository paymentRepository, RestTemplate restTemplate,
						  KafkaTemplate<String, BookingConfirmedEvent> kafkaTemplate, PaymentMapper paymentMapper,
						  @Value("${services.booking.base-url}") String bookingBaseUrl,
						  @Value("${app.kafka.booking-confirmed-topic}") String bookingConfirmedTopic) {
		this.paymentRepository = paymentRepository;
		this.restTemplate = restTemplate;
		this.kafkaTemplate = kafkaTemplate;
		this.paymentMapper = paymentMapper;
		this.bookingBaseUrl = bookingBaseUrl;
		this.bookingConfirmedTopic = bookingConfirmedTopic;
	}

	@Transactional
	public PaymentResponse pay(Long userId, String role, PaymentRequest request) {
		if (request.getBookingId() == null || request.getAmount() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "bookingId and amount are required");
		}
		PaymentStatus status = request.isForceFailure() ? PaymentStatus.FAILED : PaymentStatus.SUCCESS;
		Payment payment = paymentRepository.save(new Payment(request.getBookingId(), request.getAmount(), status));
		if (status == PaymentStatus.SUCCESS) {
			BookingResponse booking = restTemplate.postForObject(
					bookingBaseUrl + "/api/bookings/{bookingId}/confirm",
					new HttpEntity<>(authHeaders(userId, role)),
					BookingResponse.class,
					request.getBookingId());
			if (booking == null) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "booking service did not confirm booking");
			}
			kafkaTemplate.send(bookingConfirmedTopic, booking.getBookingId().toString(),
					new BookingConfirmedEvent(booking.getBookingId(), booking.getUserId(), booking.getEventId(),
							booking.getTotalAmount(), booking.getSeats(), payment.getId(), Instant.now()));
		} else {
			restTemplate.postForObject(bookingBaseUrl + "/api/bookings/{bookingId}/cancel",
					new HttpEntity<>(authHeaders(userId, role)), BookingResponse.class, request.getBookingId());
		}
		return paymentMapper.toResponse(payment);
	}

	@Transactional(readOnly = true)
	public PaymentResponse get(Long paymentId) {
		return paymentRepository.findById(paymentId).map(paymentMapper::toResponse)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "payment not found"));
	}

	private HttpHeaders authHeaders(Long userId, String role) {
		HttpHeaders headers = new HttpHeaders();
		headers.set("X-User-Id", userId.toString());
		headers.set("X-User-Role", role);
		return headers;
	}
}
