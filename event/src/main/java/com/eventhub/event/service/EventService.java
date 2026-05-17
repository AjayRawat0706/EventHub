package com.eventhub.event.service;

import com.eventhub.event.dto.*;
import com.eventhub.event.mapper.EventMapper;
import com.eventhub.event.model.*;
import com.eventhub.event.repository.EventRepository;
import com.eventhub.event.repository.SeatRepository;
import com.eventhub.event.repository.VenueRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class EventService {
	private final EventRepository eventRepository;
	private final VenueRepository venueRepository;
	private final SeatRepository seatRepository;
	private final EventMapper eventMapper;

	public EventService(EventRepository eventRepository, VenueRepository venueRepository,
						SeatRepository seatRepository, EventMapper eventMapper) {
		this.eventRepository = eventRepository;
		this.venueRepository = venueRepository;
		this.seatRepository = seatRepository;
		this.eventMapper = eventMapper;
	}

	@Transactional
	public EventResponse create(EventRequest request) {
		validateCreateRequest(request);
		Venue venue = venueRepository.save(new Venue(request.getVenueName(), request.getLocation(), request.getRows(), request.getSeatsPerRow()));
		Event event = eventRepository.save(new Event(request.getTitle(), request.getCategory(), request.getLocation(), request.getStartsAt(), request.getPrice(), venue));
		List<Seat> seats = new ArrayList<>();
		for (int row = 0; row < request.getRows(); row++) {
			char rowName = (char) ('A' + row);
			for (int number = 1; number <= request.getSeatsPerRow(); number++) {
				seats.add(new Seat(rowName + String.valueOf(number), event));
			}
		}
		seatRepository.saveAll(seats);
		return eventMapper.toEventResponse(event, seats.size());
	}

	@Transactional
	public EventResponse update(Long eventId, EventUpdateRequest request) {
		Event event = findEvent(eventId);
		if (request.getTitle() != null) event.setTitle(request.getTitle());
		if (request.getCategory() != null) event.setCategory(request.getCategory());
		if (request.getLocation() != null) event.setLocation(request.getLocation());
		if (request.getStartsAt() != null) event.setStartsAt(request.getStartsAt());
		if (request.getPrice() != null) event.setPrice(request.getPrice());
		return eventMapper.toEventResponse(event, seatRepository.countByEventId(event.getId()));
	}

	@Transactional(readOnly = true)
	public EventResponse get(Long eventId) {
		Event event = findEvent(eventId);
		return eventMapper.toEventResponse(event, seatRepository.countByEventId(event.getId()));
	}

	@Transactional(readOnly = true)
	public List<EventResponse> search(String keyword, String category, String location) {
		return eventRepository.search(blankToNull(keyword), blankToNull(category), blankToNull(location)).stream()
				.map(event -> eventMapper.toEventResponse(event, seatRepository.countByEventId(event.getId())))
				.toList();
	}

	@Transactional(readOnly = true)
	public List<SeatResponse> seats(Long eventId, SeatStatus status) {
		findEvent(eventId);
		List<Seat> seats = status == null
				? seatRepository.findByEventIdOrderBySeatNumber(eventId)
				: seatRepository.findByEventIdAndStatusOrderBySeatNumber(eventId, status);
		return seats.stream().map(eventMapper::toSeatResponse).toList();
	}

	@Transactional
	public SeatOperationResponse reserve(Long eventId, List<Long> seatIds) {
		List<Seat> seats = lockedSeats(eventId, seatIds);
		if (seats.stream().anyMatch(seat -> seat.getStatus() != SeatStatus.AVAILABLE)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "one or more seats are not available");
		}
		seats.forEach(seat -> seat.setStatus(SeatStatus.RESERVED));
		return eventMapper.toSeatOperationResponse(eventId, seats, "RESERVED");
	}

	@Transactional
	public SeatOperationResponse book(Long eventId, List<Long> seatIds) {
		List<Seat> seats = lockedSeats(eventId, seatIds);
		if (seats.stream().anyMatch(seat -> seat.getStatus() != SeatStatus.RESERVED)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "one or more seats are not reserved");
		}
		seats.forEach(seat -> seat.setStatus(SeatStatus.BOOKED));
		return eventMapper.toSeatOperationResponse(eventId, seats, "BOOKED");
	}

	@Transactional
	public SeatOperationResponse release(Long eventId, List<Long> seatIds) {
		List<Seat> seats = lockedSeats(eventId, seatIds);
		seats.stream()
				.filter(seat -> seat.getStatus() == SeatStatus.RESERVED)
				.forEach(seat -> seat.setStatus(SeatStatus.AVAILABLE));
		return eventMapper.toSeatOperationResponse(eventId, seats, "RELEASED");
	}

	private Event findEvent(Long eventId) {
		return eventRepository.findById(eventId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "event not found"));
	}

	private List<Seat> lockedSeats(Long eventId, List<Long> seatIds) {
		if (seatIds == null || seatIds.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "seatIds are required");
		}
		List<Seat> seats = seatRepository.findAllForUpdate(eventId, seatIds);
		if (seats.size() != new HashSet<>(seatIds).size()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "one or more seats were not found for this event");
		}
		return seats;
	}

	private void validateCreateRequest(EventRequest request) {
		if (request.getTitle() == null || request.getCategory() == null || request.getLocation() == null || request.getStartsAt() == null
				|| request.getPrice() == null || request.getVenueName() == null || request.getRows() <= 0 || request.getSeatsPerRow() <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "valid event, venue and seat details are required");
		}
	}

	private String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value;
	}
}
