package com.eventhub.booking.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "booking_items")
public class BookingItem {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long seatId;

	@Column(nullable = false)
	private String seatNumber;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	private Booking booking;

	public BookingItem(Long seatId, String seatNumber, Booking booking) {
		this.seatId = seatId;
		this.seatNumber = seatNumber;
		this.booking = booking;
	}
}
