package com.makers.spintheglobe.service;

import com.makers.spintheglobe.model.Destination;
import com.makers.spintheglobe.model.HolidayPreferences;
import com.makers.spintheglobe.model.Recommendation;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class HolidayRecommendationService {
	private static final List<String> BUDGETS = List.of(
			"Under £500", "£500 to £999", "£1,000 to £1,999", "£2,000 or more");
	private static final List<Destination> DESTINATIONS = List.of(
			new Destination("Krakow", "Poland", "Under £500", 11, 2, 2.5, "Cold", 1, 4, 2, 5, 2),
			new Destination("Edinburgh", "UK", "Under £500", 11, 2, 4.5, "Cold", 1, 4, 3, 5, 2),
			new Destination("Barcelona", "Spain", "Under £500", 5, 10, 2, "Hot", 4, 5, 2, 4, 2),
			new Destination("Rome", "Italy", "Under £500", 5, 9, 2.5, "Hot", 1, 5, 1, 5, 2),
			new Destination("Budapest", "Hungary", "Under £500", 5, 9, 2.5, "Hot", 1, 4, 2, 4, 5),
			new Destination("Marrakech", "Morocco", "Under £500", 3, 5, 3.5, "Hot", 1, 4, 2, 5, 3),
			new Destination("Algarve", "Portugal", "£500 to £999", 5, 10, 3, "Hot", 5, 2, 3, 2, 4),
			new Destination("Crete", "Greece", "£500 to £999", 5, 10, 4, "Hot", 5, 2, 3, 4, 4),
			new Destination("Tenerife", "Spain", "£500 to £999", 1, 12, 4.5, "Hot", 4, 2, 4, 2, 4),
			new Destination("Reykjavik", "Iceland", "£500 to £999", 10, 3, 3, "Cold", 1, 3, 5, 3, 4),
			new Destination("Tromso", "Norway", "£1,000 to £1,999", 11, 3, 4, "Cold", 1, 2, 5, 2, 2),
			new Destination("Lapland", "Finland", "£1,000 to £1,999", 12, 3, 3.5, "Cold", 1, 1, 5, 2, 3),
			new Destination("Interlaken", "Switzerland", "£1,000 to £1,999", 12, 3, 4, "Cold", 1, 1, 5, 2, 4),
			new Destination("New York", "USA", "£1,000 to £1,999", 11, 2, 8, "Cold", 1, 5, 2, 4, 1),
			new Destination("Dubai", "United Arab Emirates", "£1,000 to £1,999", 11, 3, 7, "Hot", 4, 5, 2, 2, 4),
			new Destination("Cancun", "Mexico", "£1,000 to £1,999", 12, 4, 10.5, "Hot", 5, 1, 3, 4, 4),
			new Destination("Bali", "Indonesia", "£1,000 to £1,999", 5, 9, 17, "Hot", 4, 2, 4, 4, 5),
			new Destination("Banff", "Canada", "£2,000 or more", 12, 3, 11, "Cold", 1, 1, 5, 2, 3),
			new Destination("Tokyo and Kyoto", "Japan", "£2,000 or more", 12, 2, 14, "Cold", 1, 5, 3, 5, 4),
			new Destination("Maldives", "Maldives", "£2,000 or more", 12, 4, 11, "Hot", 5, 1, 2, 1, 5));

	public List<Recommendation> recommend(HolidayPreferences preferences) {
		List<Recommendation> matchingDestinations = new ArrayList<>();
		for (Destination destination : DESTINATIONS) {
			if (matches(destination, preferences)) {
				matchingDestinations.add(new Recommendation(destination, matchPercentage(destination, preferences), false));
			}
		}
		if (matchingDestinations.isEmpty()) {
			for (Destination destination : DESTINATIONS) {
				matchingDestinations.add(new Recommendation(destination, fallbackMatchPercentage(destination, preferences), true));
			}
		}

		matchingDestinations.sort(Comparator.comparingInt(Recommendation::getMatchPercentage).reversed()
				.thenComparingInt(recommendation -> BUDGETS.indexOf(recommendation.getDestination().getBudget()))
				.thenComparingDouble(recommendation -> recommendation.getDestination().getTravelHoursFromLondon())
				.thenComparing(recommendation -> recommendation.getDestination().getCountry()));

		Map<String, Recommendation> bestByCountry = new LinkedHashMap<>();
		for (Recommendation recommendation : matchingDestinations) {
			bestByCountry.putIfAbsent(recommendation.getDestination().getCountry(), recommendation);
		}
		return bestByCountry.values().stream().limit(3).toList();
	}

	private boolean matches(Destination destination, HolidayPreferences preferences) {
		return matchesConstraints(destination, preferences) == 4;
	}

	private int matchesConstraints(Destination destination, HolidayPreferences preferences) {
		int matches = 0;
		if (BUDGETS.indexOf(destination.getBudget()) <= BUDGETS.indexOf(preferences.getBudget())) {
			matches++;
		}
		if (destination.getTravelHoursFromLondon() <= preferences.getTravelHours().doubleValue()) {
			matches++;
		}
		if ("Any".equals(preferences.getWeather()) || destination.getWeather().equals(preferences.getWeather())) {
			matches++;
		}
		if (preferences.getMonths().stream().anyMatch(month -> isAvailable(destination, month))) {
			matches++;
		}
		return matches;
	}

	private boolean isAvailable(Destination destination, int month) {
		if (destination.getMonthFrom() <= destination.getMonthTo()) {
			return month >= destination.getMonthFrom() && month <= destination.getMonthTo();
		}
		return month >= destination.getMonthFrom() || month <= destination.getMonthTo();
	}

	private int matchPercentage(Destination destination, HolidayPreferences preferences) {
		int totalWeight = preferences.getBeach() + preferences.getCity() + preferences.getOutdoors()
				+ preferences.getCultureHistory() + preferences.getWellnessRelax();
		int weightedScore = destination.getBeach() * preferences.getBeach()
				+ destination.getCity() * preferences.getCity()
				+ destination.getOutdoors() * preferences.getOutdoors()
				+ destination.getCultureHistory() * preferences.getCultureHistory()
				+ destination.getWellnessRelax() * preferences.getWellnessRelax();
		return (int) Math.round(weightedScore * 100.0 / (totalWeight * 5));
	}

	private int fallbackMatchPercentage(Destination destination, HolidayPreferences preferences) {
		return (int) Math.round(matchPercentage(destination, preferences) * matchesConstraints(destination, preferences) / 8.0);
	}
}