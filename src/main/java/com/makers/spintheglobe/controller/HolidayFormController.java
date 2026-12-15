package com.makers.spintheglobe.controller;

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
