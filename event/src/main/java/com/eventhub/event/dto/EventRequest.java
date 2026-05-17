package com.eventhub.event.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class EventRequest {
	private String title;
	private String category;
	private String location;
	private LocalDateTime startsAt;
	private BigDecimal price;
	private String venueName;
	private int rows;
	private int seatsPerRow;
}
