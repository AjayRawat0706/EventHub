package com.eventhub.notification.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BookingItemResponse {
	private Long seatId;
	private String seatNumber;
}
