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
	public BookingResponse reserve(@RequestHeader("X-User-Id") Long userId,
								   @RequestHeader("X-User-Role") String role,
								   @RequestBody CreateBookingRequest request) {
		return bookingService.reserve(userId, role, request);
	}

	@GetMapping("/{bookingId}")
	public BookingResponse get(@RequestHeader("X-User-Id") Long userId,
							   @RequestHeader("X-User-Role") String role,
							   @PathVariable Long bookingId) {
		return bookingService.get(userId, role, bookingId);
	}

	@GetMapping
	public List<BookingResponse> history(@RequestHeader("X-User-Id") Long userId) {
		return bookingService.history(userId);
	}

	@PostMapping("/{bookingId}/confirm")
	public BookingResponse confirm(@RequestHeader("X-User-Id") Long userId,
								   @RequestHeader("X-User-Role") String role,
								   @PathVariable Long bookingId) {
		return bookingService.confirm(userId, role, bookingId);
	}

	@PostMapping("/{bookingId}/cancel")
	public BookingResponse cancel(@RequestHeader("X-User-Id") Long userId,
								  @RequestHeader("X-User-Role") String role,
								  @PathVariable Long bookingId) {
		return bookingService.cancel(userId, role, bookingId);
	}
}
