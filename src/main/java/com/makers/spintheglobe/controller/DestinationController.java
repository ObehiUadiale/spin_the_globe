package com.makers.spintheglobe.controller;

import com.makers.spintheglobe.model.*;
import com.makers.spintheglobe.repository.SavesRepository;
import com.makers.spintheglobe.repository.UserRepository;
import com.makers.spintheglobe.service.DestinationScoringService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class DestinationController {

    private final DestinationScoringService scoringService;
    private final UserRepository userRepository;
    private final SavesRepository savesRepository;

    public DestinationController(
            DestinationScoringService scoringService,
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
    public ModelAndView findHoliday(
            @AuthenticationPrincipal OAuth2User principal,
            HttpSession session,
            @ModelAttribute Preferences prefs) {

        session.removeAttribute("pendingPassportSave");

        // invalid answers go back to the form with a message instead of a 500
        String error = scoringService.validate(prefs);
        if (error != null) {
            ModelAndView form = new ModelAndView("holidayPicker");
            form.addObject("error", error);
            return form;
        }

        List<Recommendation> recommendations = scoringService.rank(prefs);

        // check if any destinations matched
        if (recommendations.isEmpty()) {
            return new ModelAndView("NoResults");
        }

        List<Recommendation> topThree = recommendations.stream()
                .limit(3)
                .toList();

        List<Recommendation> topDestination = recommendations.stream()
                .limit(1)
                .toList();

        Destination destination = topDestination.getFirst().getDestination();

        MatchExplanation explanation = scoringService.explain(destination, prefs);

        ModelAndView modelAndView = new ModelAndView("ResultsPage");

        modelAndView.addObject("recommendations", topThree);
        modelAndView.addObject("topDestination", topDestination);
        modelAndView.addObject("reasonsForMatches", explanation.reasons());
        modelAndView.addObject("negatives", explanation.negatives());

        // logged-out users still get results, just nothing to save
        if (principal == null) {
            modelAndView.addObject("savedDestinationIds", List.of());
            return modelAndView;
        }

        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email)
                .orElseGet(() -> userRepository.save(new User(email, true)));

        Long userId = currentUser.getId();

        // CODE FOR ADDING A SAVE TO THE SESSION //

        Map<Long, Saves> pendingSaves = new HashMap<>();

        // looping through the top three
        for (var recommendation : topThree) {

            Destination selectedDestination = recommendation.getDestination();

            // creating a new save for each destination in the top 3
            Saves save = new Saves();
            save.setUserId(userId);
            save.setDestination(selectedDestination);
            save.setMatchPercentage(recommendation.getMatchPercentage());
            save.setTravelMonth(java.time.Month.of(prefs.month()).name());
            save.setWeather(selectedDestination.getWeather());
            save.setFlightDuration(selectedDestination.getTravelHours() + " hours");
            save.setPreferences("beach=%d, city=%d, outdoors=%d, culture=%d, wellness=%d"
                    .formatted(prefs.beach(), prefs.city(), prefs.outdoors(), prefs.culture(), prefs.wellness()));

            pendingSaves.put(selectedDestination.getId(), save);
        }

        // adding the save to the current session
        session.setAttribute("pendingPassportSave", pendingSaves);

        // retrieving the user's saved destination IDs
        List<Long> savedDestinationIds = savesRepository
                .findByUserIdOrderByCreatedAtDescIdDesc(userId)
                .stream()
                .map(save -> save.getDestination().getId())
                .toList();

        // passing the user's saved destination IDs to the results page
        modelAndView.addObject("savedDestinationIds", savedDestinationIds);

        return modelAndView;
    }
}