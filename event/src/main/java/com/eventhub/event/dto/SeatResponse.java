package com.eventhub.event.dto;

import com.eventhub.event.model.SeatStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatResponse {
	private Long seatId;
	private String seatNumber;
	private SeatStatus status;
	private Long eventId;
}
