package com.makers.spintheglobe.controller;

import com.makers.spintheglobe.model.Destination;
import com.makers.spintheglobe.model.Recommendation;
import com.makers.spintheglobe.repository.DestinationRepository;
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

    public DestinationController(
            DestinationRepository destinationRepository) {
        this.destinationRepository = destinationRepository;
    }

        @GetMapping("/holidayPicker")
        public ModelAndView holidayPicker() {

            return new ModelAndView("holidayPicker");

        }


    @PostMapping("/holidayPicker")
    public ModelAndView findHoliday(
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

        List<Recommendation> recommendations = new ArrayList<>();

        for (Destination destination : destinations) {

            // Filter by weather
            if (!weather.equals("Any")
                    && !weather.equals(destination.getWeather())) {
                continue;
            }

            // Activity score out of 60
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

        // getting the top destination and adding the reasons why
        List<Recommendation> topDestination = recommendations.stream()
                .limit(1)
                .toList();

        ModelAndView modelAndView =
                new ModelAndView("ResultsPage");

        modelAndView.addObject("recommendations", topThree);
        modelAndView.addObject("topDestination", topDestination);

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
}




