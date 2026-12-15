package com.makers.spintheglobe.controllers;

import com.makers.spintheglobe.model.HolidayPreferences;
import com.makers.spintheglobe.model.Recommendation;
import com.makers.spintheglobe.service.HolidayRecommendationService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class HolidayFormController {
	private static final List<String> MONTHS = List.of(
			"January", "February", "March", "April", "May", "June",
			"July", "August", "September", "October", "November", "December");
	private static final List<String> BUDGETS = List.of(
			"Under £500", "£500 to £999", "£1,000 to £1,999", "£2,000 or more");
	private final HolidayRecommendationService recommendationService;

	public HolidayFormController(HolidayRecommendationService recommendationService) {
		this.recommendationService = recommendationService;
	}

	@GetMapping("/details")
	public String showForm(Model model) {
		model.addAttribute("preferences", new HolidayPreferences());
		addFormOptions(model);
		return "ResultsPage";
	}

	@PostMapping("/recommendations")
	public String recommend(@ModelAttribute("preferences") HolidayPreferences preferences, Model model) {
		addFormOptions(model);
		preferences.setMonths(monthsBetween(preferences.getStartMonth(), preferences.getEndMonth()));
		String validationError = validate(preferences);
		if (validationError != null) {
			model.addAttribute("error", validationError);
			return "ResultsPage";
		}

		List<Recommendation> recommendations = recommendationService.recommend(preferences);
		model.addAttribute("recommendations", recommendations);
		model.addAttribute("fallbackRecommendations", recommendations.getFirst().isFallback());
		return "ResultsPage";
	}

	private void addFormOptions(Model model) {
		model.addAttribute("months", MONTHS);
	}

	private List<Integer> monthsBetween(Integer startMonth, Integer endMonth) {
		if (startMonth == null || endMonth == null || startMonth < 1 || startMonth > 12
				|| endMonth < 1 || endMonth > 12) {
			return List.of();
		}

		List<Integer> selectedMonths = new ArrayList<>();
		int month = startMonth;
		while (true) {
			selectedMonths.add(month);
			if (month == endMonth) {
				return selectedMonths;
			}
			month = month % 12 + 1;
		}
	}

	private String validate(HolidayPreferences preferences) {
		if (preferences.getMonths() == null || preferences.getMonths().isEmpty()
				|| preferences.getMonths().stream().anyMatch(month -> month == null || month < 1 || month > 12)) {
			return "Choose at least one valid travel month.";
		}
		if (!BUDGETS.contains(preferences.getBudget())) {
			return "Choose a budget range.";
		}
		if (preferences.getTravelHours() == null || preferences.getTravelHours().compareTo(BigDecimal.ZERO) <= 0
				|| preferences.getTravelHours().compareTo(BigDecimal.valueOf(30)) > 0) {
			return "Enter a maximum travel time between 0.5 and 30 hours.";
		}
		if (!List.of("Any", "Hot", "Cold").contains(preferences.getWeather())) {
			return "Choose your ideal weather.";
		}
		if (invalidRating(preferences.getBeach()) || invalidRating(preferences.getCity())
				|| invalidRating(preferences.getOutdoors()) || invalidRating(preferences.getCultureHistory())
				|| invalidRating(preferences.getWellnessRelax())) {
			return "Rate each trip preference from 1 to 5.";
		}
		return null;
	}

	private boolean invalidRating(Integer rating) {
		return rating == null || rating < 1 || rating > 5;
	}
}