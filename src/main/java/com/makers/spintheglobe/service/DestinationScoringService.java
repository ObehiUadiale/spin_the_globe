package com.makers.spintheglobe.service;

import com.makers.spintheglobe.model.Destination;
import com.makers.spintheglobe.model.MatchExplanation;
import com.makers.spintheglobe.model.Recommendation;
import com.makers.spintheglobe.model.TripPreferences;
import com.makers.spintheglobe.repository.DestinationRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class DestinationScoringService {

    private final DestinationRepository destinationRepository;

    public DestinationScoringService(DestinationRepository destinationRepository) {
        this.destinationRepository = destinationRepository;
    }

    /** Every destination that fits the weather, best match first. */
    public List<Recommendation> rank(TripPreferences prefs) {
        List<Recommendation> recommendations = new ArrayList<>();
        for (Destination destination : destinationRepository.findAll()) {
            if (!matchesWeather(destination, prefs)) {
                continue;
            }
            recommendations.add(new Recommendation(destination, score(destination, prefs), false));
        }
        recommendations.sort(Comparator.comparingInt(Recommendation::getMatchPercentage).reversed());
        return recommendations;
    }

    public boolean matchesWeather(Destination destination, TripPreferences prefs) {
        return "Any".equals(prefs.weather()) || prefs.weather().equals(destination.getWeather());
    }

    /** Match percentage out of 100: activities 60, budget 20, travel 20. */
    public int score(Destination destination, TripPreferences prefs) {
        // Activity score out of 60
        int difference =
                Math.abs(destination.getBeach() - prefs.beach())
                        + Math.abs(destination.getCity() - prefs.city())
                        + Math.abs(destination.getOutdoors() - prefs.outdoors())
                        + Math.abs(destination.getCulture() - prefs.culture())
                        + Math.abs(destination.getWellness() - prefs.wellness());
        double activityScore = (20 - difference) / 20.0 * 60;

        // Budget score out of 20
        int userBudget = getBudgetCategory(prefs.budget());
        int destinationBudget = getDestinationBudget(destination.getEstimatedCost());
        double budgetScore = 0;
        if (destinationBudget <= userBudget) {
            budgetScore = 20;
        } else if (destinationBudget == userBudget + 1) {
            budgetScore = 10;
        }

        // Travel score out of 20
        int extraHours = Math.max(0, destination.getTravelHours() - prefs.travelHours());
        double travelScore = Math.max(0, 20 - extraHours * 5);

        return (int) Math.round(activityScore + budgetScore + travelScore);
    }

    /** The "Why you'll love it" and "Things to consider" lists. */
    public MatchExplanation explain(Destination destination, TripPreferences prefs) {
        List<String> reasons = new ArrayList<>();
        List<String> negatives = new ArrayList<>();
        String name = destination.getName();

        // Weather
        if ("Hot".equals(destination.getWeather())) {
            reasons.add("%s is a hot destination".formatted(name));
        }
        if ("Cold".equals(destination.getWeather())) {
            reasons.add("%s is a cold destination".formatted(name));
        }

        // Budget
        int userBudget = getBudgetCategory(prefs.budget());
        int destinationBudget = getDestinationBudget(destination.getEstimatedCost());
        if (destinationBudget <= userBudget) {
            reasons.add("%s fits within your budget.".formatted(name));
        } else if (destinationBudget == userBudget + 1) {
            negatives.add("%s is slightly above your budget.".formatted(name));
        }

        // Travel time
        int extraHours = Math.max(0, destination.getTravelHours() - prefs.travelHours());
        if (extraHours == 0) {
            reasons.add("%s fits within your travel time".formatted(name));
        } else {
            negatives.add("The travel time for %s is %s hours above your travel time".formatted(name, extraHours));
        }

        // Activities
        checkPreference("beaches", destination.getBeach(), prefs.beach(), name, reasons, negatives);
        checkPreference("city life", destination.getCity(), prefs.city(), name, reasons, negatives);
        checkPreference("outdoor activities", destination.getOutdoors(), prefs.outdoors(), name, reasons, negatives);
        checkPreference("culture", destination.getCulture(), prefs.culture(), name, reasons, negatives);
        checkPreference("wellness", destination.getWellness(), prefs.wellness(), name, reasons, negatives);

        return new MatchExplanation(reasons, negatives);
    }

    int getBudgetCategory(String budget) {
        return switch (budget) {
            case "Under £500" -> 1;
            case "£500 to £999" -> 2;
            case "£1,000 to £1,999" -> 3;
            case "£2,000 or more" -> 4;
            default -> throw new IllegalArgumentException("Invalid budget");
        };
    }

    int getDestinationBudget(int cost) {
        if (cost < 500) return 1;
        if (cost < 1000) return 2;
        if (cost < 2000) return 3;
        return 4;
    }

    private void checkPreference(String activity, int destinationRating, int userRating,
                                 String destinationName, List<String> reasons, List<String> negatives) {
        if (userRating >= 4 && destinationRating >= 4) {
            reasons.add("%s is a great destination for %s.".formatted(destinationName, activity));
        } else if (userRating >= 4 && destinationRating <= 2) {
            negatives.add("%s may not be the best destination for %s.".formatted(destinationName, activity));
        } else if (userRating <= 2 && destinationRating >= 4) {
            negatives.add("%s is known for %s, which isn't one of your preferred activities."
                    .formatted(destinationName, activity));
        }
    }
}