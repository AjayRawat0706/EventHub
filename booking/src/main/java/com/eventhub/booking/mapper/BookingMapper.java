package com.eventhub.booking.mapper;

import com.eventhub.booking.dto.BookingItemResponse;
import com.eventhub.booking.dto.BookingResponse;
import com.eventhub.booking.model.Booking;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BookingMapper {

	public BookingResponse toResponse(Booking booking) {
		List<BookingItemResponse> seats = booking.getItems().stream()
				.map(item -> new BookingItemResponse(item.getSeatId(), item.getSeatNumber()))
				.toList();
		return new BookingResponse(booking.getId(), booking.getUserId(), booking.getEventId(),
				booking.getStatus(), booking.getTotalAmount(), seats, booking.getCreatedAt());
	}
}
