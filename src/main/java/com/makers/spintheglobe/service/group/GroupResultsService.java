package com.makers.spintheglobe.service.group;

import com.makers.spintheglobe.model.Destination;
import com.makers.spintheglobe.model.Preferences;
import com.makers.spintheglobe.model.group.*;
import com.makers.spintheglobe.repository.DestinationRepository;
import com.makers.spintheglobe.repository.group.GroupResponseRepository;
import com.makers.spintheglobe.service.DestinationScoringService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GroupResultsService {

    public static final int MIN_ANSWERS = 1;
    public static final int TOP_N = 5;
    /** Share of the group score from the average; the rest comes from the lowest score. */
    public static final double AVERAGE_WEIGHT = 0.7;
    /** Wrong weather multiplies that person's score by this (0.5 = halved). */
    public static final double WRONG_WEATHER_MULTIPLIER = 0.5;

    private final GroupResponseRepository responseRepository;
    private final DestinationRepository destinationRepository;
    private final DestinationScoringService scoringService;
    private final GroupService groupService;

    public GroupResultsService(GroupResponseRepository responseRepository,
                               DestinationRepository destinationRepository,
                               DestinationScoringService scoringService,
                               GroupService groupService) {
        this.responseRepository = responseRepository;
        this.destinationRepository = destinationRepository;
        this.scoringService = scoringService;
        this.groupService = groupService;
    }

    /** Everything the results page and the JSON endpoint need, worked out fresh. */
    public GroupResultsSummary summarise(TripGroup group) {
        List<GroupMember> members = groupService.getActiveMembers(group);
        List<GroupResponse> responses = activeResponses(group, members);
        return new GroupResultsSummary(responses.size(), members.size(), rank(responses));
    }

    /** Answers from people who are still in the group (ignores anyone who left). */
    public List<GroupResponse> activeResponses(TripGroup group) {
        return activeResponses(group, groupService.getActiveMembers(group));
    }

    private List<GroupResponse> activeResponses(TripGroup group, List<GroupMember> members) {
        Set<Long> activeUserIds = members.stream()
                .map(member -> member.getUser().getId())
                .collect(Collectors.toSet());
        return responseRepository.findByGroup(group).stream()
                .filter(response -> activeUserIds.contains(response.getUser().getId()))
                .toList();
    }

    /** Top destinations for the group, best first. */
    public List<GroupRecommendation> rank(List<GroupResponse> responses) {
        if (responses.isEmpty()) {
            return List.of();
        }
        List<GroupRecommendation> results = new ArrayList<>();

        for (Destination destination : destinationRepository.findAll()) {
            List<MemberScore> memberScores = new ArrayList<>();

            for (GroupResponse response : responses) {
                Preferences prefs = toPreferences(response);
                boolean weatherMatches = scoringService.matchesWeather(destination, prefs);
                int rawScore = scoringService.score(destination, prefs);
                int score = weatherMatches
                        ? rawScore
                        : (int) Math.round(rawScore * WRONG_WEATHER_MULTIPLIER);
                memberScores.add(new MemberScore(response.getUser(), score, weatherMatches));
            }

            List<Integer> scores = memberScores.stream().map(MemberScore::score).toList();
            results.add(new GroupRecommendation(destination, combine(scores), memberScores));
        }

        results.sort(Comparator.comparingInt(GroupRecommendation::groupScore).reversed());
        return results.stream().limit(TOP_N).toList();
    }

    /** AVERAGE_WEIGHT of the group average + the rest from the least happy person's score. */
    public static int combine(List<Integer> scores) {
        double average = scores.stream().mapToInt(Integer::intValue).average().orElse(0);
        int lowest = scores.stream().mapToInt(Integer::intValue).min().orElse(0);
        return (int) Math.round(AVERAGE_WEIGHT * average + (1 - AVERAGE_WEIGHT) * lowest);
    }

    private Preferences toPreferences(GroupResponse r) {
        return new Preferences(
                r.getBudget(), r.getWeather(), r.getTravelHours(), r.getTravelMonth(),
                r.getBeach(), r.getCity(), r.getOutdoors(), r.getCulture(), r.getWellness());
    }
}