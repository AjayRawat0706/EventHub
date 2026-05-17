package com.eventhub.event.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "venues")
public class Venue {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false)
	private String location;

	@Column(nullable = false)
	private int rows;

	@Column(nullable = false)
	private int seatsPerRow;

	public Venue(String name, String location, int rows, int seatsPerRow) {
		this.name = name;
		this.location = location;
		this.rows = rows;
		this.seatsPerRow = seatsPerRow;
	}
}
