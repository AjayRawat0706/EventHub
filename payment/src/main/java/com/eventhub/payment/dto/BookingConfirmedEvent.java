package com.eventhub.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingConfirmedEvent {
	private Long bookingId;
	private Long userId;
	private Long eventId;
	private BigDecimal totalAmount;
	private List<BookingItemResponse> seats;
	private Long paymentId;
	private Instant confirmedAt;
}
