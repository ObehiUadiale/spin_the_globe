package com.makers.spintheglobe.model;

public record TripPreferences(
        String budget,
        String weather,
        int travelHours,
        int month,
        int beach,
        int city,
        int outdoors,
        int culture,
        int wellness
) {}