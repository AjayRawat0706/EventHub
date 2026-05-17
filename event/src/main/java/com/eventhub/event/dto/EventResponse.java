package com.eventhub.event.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {
	private Long eventId;
	private String title;
	private String category;
	private String location;
	private LocalDateTime startsAt;
	private BigDecimal price;
	private Long venueId;
	private String venueName;
	private long seatCount;
}
