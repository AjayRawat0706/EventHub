package com.eventhub.event.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class SeatOperationRequest {
	private List<Long> seatIds;
}
