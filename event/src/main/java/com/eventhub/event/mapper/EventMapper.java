package com.eventhub.event.mapper;

import com.eventhub.event.dto.EventResponse;
import com.eventhub.event.dto.SeatOperationResponse;
import com.eventhub.event.dto.SeatResponse;
import com.eventhub.event.model.Event;
import com.eventhub.event.model.Seat;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class EventMapper {

	public EventResponse toEventResponse(Event event, long seatCount) {
		return new EventResponse(event.getId(), event.getTitle(), event.getCategory(), event.getLocation(),
				event.getStartsAt(), event.getPrice(), event.getVenue().getId(), event.getVenue().getName(), seatCount);
	}

	public SeatResponse toSeatResponse(Seat seat) {
		return new SeatResponse(seat.getId(), seat.getSeatNumber(), seat.getStatus(), seat.getEvent().getId());
	}

	public SeatOperationResponse toSeatOperationResponse(Long eventId, List<Seat> seats, String status) {
		BigDecimal total = seats.stream()
				.map(seat -> seat.getEvent().getPrice())
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		return new SeatOperationResponse(eventId, seats.stream().map(this::toSeatResponse).toList(), total, status);
	}
}
