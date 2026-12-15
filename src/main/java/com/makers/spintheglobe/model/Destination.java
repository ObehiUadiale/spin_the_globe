package com.makers.spintheglobe.model;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Getter
@Setter
@Data
@Entity
@Table(name = "destinations")

public class Destination {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String name;

	private String country;

	@Column(name = "estimated_cost")
	private int estimatedCost;

	@Column(name = "travel_hours", precision = 4, scale = 1)
	private int travelHours;

	private String weather;

	private int beach;

	private int city;

	private int outdoors;

	private int culture;

	private int wellness;

	private String description;


	@Column(name = "image_url")
	private String imageUrl;

	private Double latitude;

	private Double longitude;
}

