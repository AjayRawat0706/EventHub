package com.eventhub.booking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SeatResponse {
	private Long seatId;
	private String seatNumber;
	private String status;
	private Long eventId;
}
