package com.eventhub.booking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class CreateBookingRequest {
	private Long userId;
	private Long eventId;
	private List<Long> seatIds;
}
