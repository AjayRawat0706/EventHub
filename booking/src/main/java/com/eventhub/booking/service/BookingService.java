package com.eventhub.booking.service;

import com.eventhub.booking.dto.*;
import com.eventhub.booking.mapper.BookingMapper;
import com.eventhub.booking.model.Booking;
import com.eventhub.booking.model.BookingItem;
import com.eventhub.booking.model.BookingStatus;
import com.eventhub.booking.repository.BookingItemRepository;
import com.eventhub.booking.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BookingService {
	private final BookingRepository bookingRepository;
	private final BookingItemRepository bookingItemRepository;
	private final RestTemplate restTemplate;
	private final BookingMapper bookingMapper;
	private final String eventBaseUrl;

	public BookingService(BookingRepository bookingRepository, BookingItemRepository bookingItemRepository,
						  RestTemplate restTemplate, BookingMapper bookingMapper,
						  @Value("${services.event.base-url}") String eventBaseUrl) {
		this.bookingRepository = bookingRepository;
		this.bookingItemRepository = bookingItemRepository;
		this.restTemplate = restTemplate;
		this.bookingMapper = bookingMapper;
		this.eventBaseUrl = eventBaseUrl;
	}

	@Transactional
	public BookingResponse reserve(CreateBookingRequest request) {
		if (request.getUserId() == null || request.getEventId() == null || request.getSeatIds() == null || request.getSeatIds().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId, eventId and seatIds are required");
		}
		SeatOperationResponse reserved = restTemplate.postForObject(
				eventBaseUrl + "/api/events/{eventId}/seats/reserve",
				new SeatOperationRequest(request.getSeatIds()),
				SeatOperationResponse.class,
				request.getEventId());
		if (reserved == null) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "event service did not return reservation details");
		}
		Booking booking = bookingRepository.save(new Booking(request.getUserId(), request.getEventId(), BookingStatus.PENDING, reserved.getTotalAmount()));
		List<BookingItem> items = reserved.getSeats().stream()
				.map(seat -> new BookingItem(seat.getSeatId(), seat.getSeatNumber(), booking))
				.toList();
		booking.getItems().addAll(bookingItemRepository.saveAll(items));
		return bookingMapper.toResponse(booking);
	}

	@Transactional(readOnly = true)
	public BookingResponse get(Long bookingId) {
		return bookingMapper.toResponse(find(bookingId));
	}

	@Transactional(readOnly = true)
	public List<BookingResponse> history(Long userId) {
		return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId).stream().map(bookingMapper::toResponse).toList();
	}

	@Transactional
	public BookingResponse confirm(Long bookingId) {
		Booking booking = find(bookingId);
		if (booking.getStatus() == BookingStatus.CONFIRMED) {
			return bookingMapper.toResponse(booking);
		}
		if (booking.getStatus() != BookingStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "only pending bookings can be confirmed");
		}
		restTemplate.postForObject(
				eventBaseUrl + "/api/events/{eventId}/seats/book",
				new SeatOperationRequest(booking.getItems().stream().map(BookingItem::getSeatId).toList()),
				SeatOperationResponse.class,
				booking.getEventId());
		booking.setStatus(BookingStatus.CONFIRMED);
		return bookingMapper.toResponse(booking);
	}

	@Transactional
	public BookingResponse cancel(Long bookingId) {
		Booking booking = find(bookingId);
		if (booking.getStatus() == BookingStatus.CANCELLED) {
			return bookingMapper.toResponse(booking);
		}
		if (booking.getStatus() == BookingStatus.PENDING) {
			restTemplate.postForObject(
					eventBaseUrl + "/api/events/{eventId}/seats/release",
					new SeatOperationRequest(booking.getItems().stream().map(BookingItem::getSeatId).toList()),
					SeatOperationResponse.class,
					booking.getEventId());
		}
		booking.setStatus(BookingStatus.CANCELLED);
		return bookingMapper.toResponse(booking);
	}

	private Booking find(Long bookingId) {
		return bookingRepository.findById(bookingId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "booking not found"));
	}
}
