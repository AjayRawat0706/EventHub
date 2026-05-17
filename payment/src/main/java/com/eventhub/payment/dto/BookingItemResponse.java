package com.eventhub.payment.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BookingItemResponse {
	private Long seatId;
	private String seatNumber;
}
