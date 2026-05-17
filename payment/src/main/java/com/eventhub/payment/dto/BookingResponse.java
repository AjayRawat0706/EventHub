package com.eventhub.payment.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
public class BookingResponse {
	private Long bookingId;
	private Long userId;
	private Long eventId;
	private String bookingStatus;
	private BigDecimal totalAmount;
	private List<BookingItemResponse> seats;
	private Instant createdAt;
}
