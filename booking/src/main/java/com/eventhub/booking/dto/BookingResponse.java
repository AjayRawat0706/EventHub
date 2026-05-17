package com.eventhub.booking.dto;

import com.eventhub.booking.model.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {
	private Long bookingId;
	private Long userId;
	private Long eventId;
	private BookingStatus bookingStatus;
	private BigDecimal totalAmount;
	private List<BookingItemResponse> seats;
	private Instant createdAt;
}
