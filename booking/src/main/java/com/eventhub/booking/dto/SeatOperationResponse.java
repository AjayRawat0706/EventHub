package com.eventhub.booking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
public class SeatOperationResponse {
	private Long eventId;
	private List<SeatResponse> seats;
	private BigDecimal totalAmount;
	private String status;
}
