package com.makers.spintheglobe.controller;

import com.makers.spintheglobe.model.Destination;
import com.makers.spintheglobe.model.Recommendation;
import com.makers.spintheglobe.model.Saves;
import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.repository.DestinationRepository;
import com.makers.spintheglobe.repository.SavesRepository;
import com.makers.spintheglobe.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
public class DestinationController {


    private final DestinationRepository destinationRepository;
    private final UserRepository userRepository;
    private final SavesRepository savesRepository;

    public DestinationController(
            DestinationRepository destinationRepository,
            UserRepository userRepository,
            SavesRepository savesRepository) {
        this.destinationRepository = destinationRepository;
        this.userRepository = userRepository;
        this.savesRepository = savesRepository;
    }

        @GetMapping("/holidayPicker")
        public ModelAndView holidayPicker() {

            return new ModelAndView("holidayPicker");

        }

//logic when submitting the form for preferences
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


        Iterable<Destination> destinations =
                destinationRepository.findAll();
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email)
                .orElseGet(() -> userRepository.save(new User(email, true)));
        Long userId = currentUser.getId();

        List<Recommendation> recommendations = new ArrayList<>();
        List<String> reasonsForMatches = new ArrayList<>();
        List<String> negatives = new ArrayList<>();

        for (Destination destination : destinations) {

            // Only suggesting holidays with appropriate weather
            if (!weather.equals("Any")
                    && !weather.equals(destination.getWeather())) {
                continue;
            }
            // Activity score out of 60, abs makes it a whole number
            int difference =
                    Math.abs(destination.getBeach() - beach)
                            + Math.abs(destination.getCity() - city)
                            + Math.abs(destination.getOutdoors() - outdoors)
                            + Math.abs(destination.getCulture() - culture)
                            + Math.abs(destination.getWellness() - wellness);

            double activityScore = (20 - difference) / 20.0 * 60;

            // Budget score out of 20
            int userBudget = getBudgetCategory(budget);

            int destinationBudget =
                    getDestinationBudget(destination.getEstimatedCost());

            double budgetScore = 0;

            if (destinationBudget <= userBudget) {
                budgetScore = 20;
            } else if (destinationBudget == userBudget + 1) {
                budgetScore = 10;
            }

            // Travel score out of 20
            int extraHours = Math.max(
                    0, destination.getTravelHours() - travelHours
            );

            double travelScore = Math.max(0, 20 - extraHours * 5);

            // Calculate overall match percentage
            int matchPercentage = (int) Math.round(
                    activityScore + budgetScore + travelScore
            );

            recommendations.add(
                    new Recommendation(
                            destination,
                            matchPercentage,
                            false
                    )
            );
        }

        // Check if any destinations matched
        if (recommendations.isEmpty()) {

            ModelAndView modelAndView =
                    new ModelAndView("NoResults");

            return modelAndView;
        }


        // Sort from highest to lowest match
        recommendations.sort(
                Comparator.comparingInt(
                        Recommendation::getMatchPercentage
                ).reversed()
        );

        // Select the top three destinations
        List<Recommendation> topThree = recommendations.stream()
                .limit(3)
                .toList();

        // getting the top destination
        List<Recommendation> topDestination = recommendations.stream()
                .limit(1)
                .toList();



       String destinationWeather = topDestination.getFirst().getDestination().getWeather();
       String destinationName = topDestination.getFirst().getDestination().getName();


// adding reasons for weather
        if ("Hot".equals(destinationWeather)) {
            reasonsForMatches.add(
                    "%s is a hot destination".formatted(destinationName)
            );
        }
        if ("Cold".equals(destinationWeather)) {
            reasonsForMatches.add(
                    "%s is a cold destination".formatted(destinationName)
            );
        }
        int userBudget = getBudgetCategory(budget);

        int destinationBudget =
                getDestinationBudget(topDestination.getFirst().getDestination().getEstimatedCost());

//adding reasons for budget
        if (destinationBudget <= userBudget) {
            reasonsForMatches.add("%s fits within your budget.".formatted(destinationName));
        } else if (destinationBudget == userBudget + 1) {
            negatives.add("%s is slightly above your budget.".formatted(destinationName));
        }

        int extraHours = Math.max(
                0, topDestination.getFirst().getDestination().getTravelHours() - travelHours
        );

        if (extraHours == 0) {
            reasonsForMatches.add(
                    "%s fits within your travel time".formatted(destinationName)
            );
        }
            else  {
                negatives.add(
                        "The travel time for %s is %s hours above your travel time".formatted(destinationName, extraHours)
                );

            }

        Destination destination = topDestination.getFirst().getDestination();

        checkPreference("beaches", destination.getBeach(), beach,
                destinationName, reasonsForMatches, negatives);

        checkPreference("city life", destination.getCity(), city,
                destinationName, reasonsForMatches, negatives);

        checkPreference("outdoor activities", destination.getOutdoors(), outdoors,
                destinationName, reasonsForMatches, negatives);

        checkPreference("culture", destination.getCulture(), culture,
                destinationName, reasonsForMatches, negatives);

        checkPreference("wellness", destination.getWellness(), wellness,
                destinationName, reasonsForMatches, negatives);


        // code to set the destination as discovered

        ModelAndView modelAndView =
                new ModelAndView("ResultsPage");

        modelAndView.addObject("recommendations", topThree);
        modelAndView.addObject("topDestination", topDestination);
        modelAndView.addObject("topDestination", topDestination);
        modelAndView.addObject("reasonsForMatches", reasonsForMatches);
        modelAndView.addObject("negatives", negatives);

        // creating a new save
        Saves save = new Saves();
        save.setUserId(userId);
        save.setDestination(destination);
        save.setMatchPercentage(topDestination.getFirst().getMatchPercentage());
        save.setTravelMonth(java.time.Month.of(month).name()); // assumes month is 1-12
        save.setWeather(destination.getWeather());
        save.setFlightDuration(destination.getTravelHours() + " hours");
        save.setPreferences("beach=%d, city=%d, outdoors=%d, culture=%d, wellness=%d"
                .formatted(beach, city, outdoors, culture, wellness));
        savesRepository.save(save);


        return modelAndView;
    }

    private int getBudgetCategory(String budget) {
        return switch (budget) {
            case "Under £500" -> 1;
            case "£500 to £999" -> 2;
            case "£1,000 to £1,999" -> 3;
            case "£2,000 or more" -> 4;
            default -> throw new IllegalArgumentException("Invalid budget");
        };
    }

    private int getDestinationBudget(int cost) {
        if (cost < 500) {
            return 1;
        } else if (cost < 1000) {
            return 2;
        } else if (cost < 2000) {
            return 3;
        } else {
            return 4;
        }
    }
    private void checkPreference(
            String activity,
            int destinationRating,
            int userRating,
            String destinationName,
            List<String> reasonsForMatches,
            List<String> negatives) {

        if (userRating >= 4 && destinationRating >= 4) {

            reasonsForMatches.add(
                    "%s is a great destination for %s."
                            .formatted(destinationName, activity)
            );

        } else if (userRating >= 4 && destinationRating <= 2) {

            negatives.add(
                    "%s may not be the best destination for %s."
                            .formatted(destinationName, activity)
            );

        } else if (userRating <= 2 && destinationRating >= 4) {

            negatives.add(
                    "%s is known for %s, which isn't one of your preferred activities."
                            .formatted(destinationName, activity)
            );
        }
    }
}




