package com.eventhub.event.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "events")
public class Event {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String title;

	@Column(nullable = false)
	private String category;

	@Column(nullable = false)
	private String location;

	@Column(nullable = false)
	private LocalDateTime startsAt;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal price;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	private Venue venue;

	public Event(String title, String category, String location, LocalDateTime startsAt, BigDecimal price, Venue venue) {
		this.title = title;
		this.category = category;
		this.location = location;
		this.startsAt = startsAt;
		this.price = price;
		this.venue = venue;
	}
}
