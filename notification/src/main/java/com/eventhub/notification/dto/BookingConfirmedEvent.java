package com.eventhub.notification.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
public class BookingConfirmedEvent {
	private Long bookingId;
	private Long userId;
	private Long eventId;
	private BigDecimal totalAmount;
	private List<BookingItemResponse> seats;
	private Long paymentId;
	private Instant confirmedAt;
}
