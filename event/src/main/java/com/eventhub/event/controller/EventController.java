package com.eventhub.event.controller;

import com.eventhub.event.dto.*;
import com.eventhub.event.model.SeatStatus;
import com.eventhub.event.service.EventService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {
	private final EventService eventService;

	public EventController(EventService eventService) {
		this.eventService = eventService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public EventResponse create(@RequestBody EventRequest request) {
		return eventService.create(request);
	}

	@PutMapping("/{eventId}")
	public EventResponse update(@PathVariable Long eventId, @RequestBody EventUpdateRequest request) {
		return eventService.update(eventId, request);
	}

	@GetMapping("/{eventId}")
	public EventResponse get(@PathVariable Long eventId) {
		return eventService.get(eventId);
	}

	@GetMapping("/search")
	public List<EventResponse> search(@RequestParam(required = false) String keyword,
									  @RequestParam(required = false) String category,
									  @RequestParam(required = false) String location) {
		return eventService.search(keyword, category, location);
	}

	@GetMapping("/{eventId}/seats")
	public List<SeatResponse> seats(@PathVariable Long eventId, @RequestParam(required = false) SeatStatus status) {
		return eventService.seats(eventId, status);
	}

	@PostMapping("/{eventId}/seats/reserve")
	public SeatOperationResponse reserve(@PathVariable Long eventId, @RequestBody SeatOperationRequest request) {
		return eventService.reserve(eventId, request.getSeatIds());
	}

	@PostMapping("/{eventId}/seats/book")
	public SeatOperationResponse book(@PathVariable Long eventId, @RequestBody SeatOperationRequest request) {
		return eventService.book(eventId, request.getSeatIds());
	}

	@PostMapping("/{eventId}/seats/release")
	public SeatOperationResponse release(@PathVariable Long eventId, @RequestBody SeatOperationRequest request) {
		return eventService.release(eventId, request.getSeatIds());
	}
}
