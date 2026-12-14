package com.makers.spintheglobe.service;

import com.makers.spintheglobe.model.HolidayPreferences;
import com.makers.spintheglobe.model.Recommendation;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HolidayRecommendationServiceTest {
	private final HolidayRecommendationService service = new HolidayRecommendationService();

	@Test
	void filtersByMonthBudgetWeatherAndTravelTimeAndRanksByInterests() {
		HolidayPreferences preferences = preferences(List.of(5), "Under £500", "Hot", "4.5");
		preferences.setBeach(1);
		preferences.setCity(5);
		preferences.setOutdoors(1);
		preferences.setCultureHistory(5);
		preferences.setWellnessRelax(1);

		List<Recommendation> recommendations = service.recommend(preferences);

		assertEquals("Rome", recommendations.getFirst().getDestination().getName());
		assertTrue(recommendations.stream().allMatch(recommendation ->
				recommendation.getDestination().getBudget().equals("Under £500")
						&& recommendation.getDestination().getWeather().equals("Hot")
						&& recommendation.getDestination().getTravelHoursFromLondon() <= 4.5));
	}

	@Test
	void filtersByMaximumTravelTimeFromLondonIncludingExactLimit() {
		HolidayPreferences preferences = preferences(List.of(5), "Under £500", "Hot", "2");

		List<Recommendation> recommendations = service.recommend(preferences);

		assertEquals(List.of("Barcelona"), recommendations.stream()
				.map(recommendation -> recommendation.getDestination().getName()).toList());
	}

	@Test
	void includesWrapAroundSeasonWhenSelectedMonthIsJanuary() {
		HolidayPreferences preferences = preferences(List.of(1), "£500 to £999", "Cold", "3");

		List<Recommendation> recommendations = service.recommend(preferences);

		assertEquals("Reykjavik", recommendations.getFirst().getDestination().getName());
	}

	@Test
	void returnsLowScoringFallbackWhenEveryDestinationExceedsConstraints() {
		HolidayPreferences preferences = preferences(List.of(7), "Under £500", "Cold", "1");

		List<Recommendation> recommendations = service.recommend(preferences);

		assertFalse(recommendations.isEmpty());
		assertTrue(recommendations.getFirst().getMatchPercentage() <= 50);
	}

	private HolidayPreferences preferences(List<Integer> months, String budget, String weather, String travelHours) {
		HolidayPreferences preferences = new HolidayPreferences();
		preferences.setMonths(months);
		preferences.setBudget(budget);
		preferences.setWeather(weather);
		preferences.setTravelHours(new BigDecimal(travelHours));
		return preferences;
	}
}