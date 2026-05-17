package com.eventhub.event.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class EventUpdateRequest {
	private String title;
	private String category;
	private String location;
	private LocalDateTime startsAt;
	private BigDecimal price;
}
