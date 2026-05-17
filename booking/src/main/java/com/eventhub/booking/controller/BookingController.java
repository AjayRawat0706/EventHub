package com.eventhub.booking.controller;

import com.eventhub.booking.dto.BookingResponse;
import com.eventhub.booking.dto.CreateBookingRequest;
import com.eventhub.booking.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
	private final BookingService bookingService;

	public BookingController(BookingService bookingService) {
		this.bookingService = bookingService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public BookingResponse reserve(@RequestBody CreateBookingRequest request) {
		return bookingService.reserve(request);
	}

	@GetMapping("/{bookingId}")
	public BookingResponse get(@PathVariable Long bookingId) {
		return bookingService.get(bookingId);
	}

	@GetMapping("/user/{userId}")
	public List<BookingResponse> history(@PathVariable Long userId) {
		return bookingService.history(userId);
	}

	@PostMapping("/{bookingId}/confirm")
	public BookingResponse confirm(@PathVariable Long bookingId) {
		return bookingService.confirm(bookingId);
	}

	@PostMapping("/{bookingId}/cancel")
	public BookingResponse cancel(@PathVariable Long bookingId) {
		return bookingService.cancel(bookingId);
	}
}
