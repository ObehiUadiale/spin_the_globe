package com.makers.spintheglobe.controller;

import com.makers.spintheglobe.model.*;
import com.makers.spintheglobe.repository.SavesRepository;
import com.makers.spintheglobe.repository.UserRepository;
import com.makers.spintheglobe.service.DestinationScoringService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
public class DestinationController {

    private final DestinationScoringService scoringService;
    private final UserRepository userRepository;
    private final SavesRepository savesRepository;

    public DestinationController(DestinationScoringService scoringService,
                                 UserRepository userRepository,
                                 SavesRepository savesRepository) {
        this.scoringService = scoringService;
        this.userRepository = userRepository;
        this.savesRepository = savesRepository;
    }

    @GetMapping("/holidayPicker")
    public ModelAndView holidayPicker() {
        return new ModelAndView("holidayPicker");
    }

    // logic when submitting the form for preferences
    @PostMapping("/holidayPicker")
    public ModelAndView findHoliday(@AuthenticationPrincipal OAuth2User principal,
                                    @RequestParam String budget,
                                    @RequestParam String weather,
                                    @RequestParam int travelHours,
                                    @RequestParam int month,
                                    @RequestParam int beach,
                                    @RequestParam int city,
                                    @RequestParam int outdoors,
                                    @RequestParam int culture,
                                    @RequestParam int wellness) {

        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email)
                .orElseGet(() -> userRepository.save(new User(email, true)));

        TripPreferences prefs = new TripPreferences(
                budget, weather, travelHours, month, beach, city, outdoors, culture, wellness);

        List<Recommendation> recommendations = scoringService.rank(prefs);

        // Check if any destinations matched
        if (recommendations.isEmpty()) {
            return new ModelAndView("NoResults");
        }

        List<Recommendation> topThree = recommendations.stream().limit(3).toList();
        List<Recommendation> topDestination = recommendations.stream().limit(1).toList();
        Destination destination = topDestination.getFirst().getDestination();
        MatchExplanation explanation = scoringService.explain(destination, prefs);

        ModelAndView modelAndView = new ModelAndView("ResultsPage");
        modelAndView.addObject("recommendations", topThree);
        modelAndView.addObject("topDestination", topDestination);
        modelAndView.addObject("reasonsForMatches", explanation.reasons());
        modelAndView.addObject("negatives", explanation.negatives());

        // creating a new save
        Saves save = new Saves();
        save.setUserId(currentUser.getId());
        save.setDestination(destination);
        save.setMatchPercentage(topDestination.getFirst().getMatchPercentage());
        save.setTravelMonth(java.time.Month.of(month).name());
        save.setWeather(destination.getWeather());
        save.setFlightDuration(destination.getTravelHours() + " hours");
        save.setPreferences("beach=%d, city=%d, outdoors=%d, culture=%d, wellness=%d"
                .formatted(beach, city, outdoors, culture, wellness));
        savesRepository.save(save);

        return modelAndView;
    }
}