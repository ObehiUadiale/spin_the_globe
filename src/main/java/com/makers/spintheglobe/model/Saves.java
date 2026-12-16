package com.makers.spintheglobe.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "saves")
public class Saves {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @ManyToOne
    @JoinColumn(name = "destination_id")
    private Destination destination;

    @Column(name = "match_percentage")
    private int matchPercentage;

    @Column(name = "travel_month")
    private String travelMonth;

    private String weather;

    @Column(name = "flight_duration")
    private String flightDuration;

    private String preferences;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

}
