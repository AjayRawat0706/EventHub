package com.eventhub.event.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "seats", uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "seat_number"}))
public class Seat {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "seat_number", nullable = false)
	private String seatNumber;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private SeatStatus status = SeatStatus.AVAILABLE;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	private Event event;

	public Seat(String seatNumber, Event event) {
		this.seatNumber = seatNumber;
		this.event = event;
	}
}
