package com.makers.spintheglobe.model.group;

import com.makers.spintheglobe.model.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "group_responses")
public class GroupResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "group_id")
    private TripGroup group;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String budget;
    private String weather;

    @Column(name = "travel_hours")
    private Integer travelHours;

    @Column(name = "travel_month")
    private Integer travelMonth;

    private Integer beach;
    private Integer city;
    private Integer outdoors;
    private Integer culture;
    private Integer wellness;

    @Column(name = "submitted_at", insertable = false, updatable = false)
    private LocalDateTime submittedAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}