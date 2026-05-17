package com.eventhub.event.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatOperationResponse {
	private Long eventId;
	private List<SeatResponse> seats;
	private BigDecimal totalAmount;
	private String status;
}
