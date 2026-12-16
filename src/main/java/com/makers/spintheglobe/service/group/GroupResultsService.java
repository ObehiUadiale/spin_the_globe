package com.makers.spintheglobe.service.group;

import com.makers.spintheglobe.model.Destination;
import com.makers.spintheglobe.model.TripPreferences;
import com.makers.spintheglobe.model.group.GroupRecommendation;
import com.makers.spintheglobe.model.group.GroupResponse;
import com.makers.spintheglobe.model.group.MemberScore;
import com.makers.spintheglobe.model.group.TripGroup;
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

    public static final int MIN_ANSWERS = 2;
    public static final int TOP_N = 5;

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

    /** Answers from people who are still in the group (ignores anyone who left). */
    public List<GroupResponse> activeResponses(TripGroup group) {
        Set<Long> activeUserIds = groupService.getActiveMembers(group).stream()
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
                TripPreferences prefs = toPreferences(response);
                // Wrong weather counts as 0 for that person instead of removing the destination
                int score = scoringService.matchesWeather(destination, prefs)
                        ? scoringService.score(destination, prefs)
                        : 0;
                memberScores.add(new MemberScore(response.getUser(), score));
            }
            List<Integer> scores = memberScores.stream().map(MemberScore::score).toList();
            results.add(new GroupRecommendation(destination, combine(scores), memberScores));
        }

        results.sort(Comparator.comparingInt(GroupRecommendation::groupScore).reversed());
        return results.stream().limit(TOP_N).toList();
    }

    /** 70% group average + 30% the least happy person's score. */
    public static int combine(List<Integer> scores) {
        double average = scores.stream().mapToInt(Integer::intValue).average().orElse(0);
        int lowest = scores.stream().mapToInt(Integer::intValue).min().orElse(0);
        return (int) Math.round(0.7 * average + 0.3 * lowest);
    }

    private TripPreferences toPreferences(GroupResponse r) {
        return new TripPreferences(
                r.getBudget(), r.getWeather(), r.getTravelHours(), r.getTravelMonth(),
                r.getBeach(), r.getCity(), r.getOutdoors(), r.getCulture(), r.getWellness());
    }
}