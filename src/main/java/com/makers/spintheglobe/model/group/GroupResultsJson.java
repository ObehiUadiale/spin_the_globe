package com.makers.spintheglobe.model.group;

import java.util.List;

public record GroupResultsJson(int answeredCount, int memberCount, List<Result> results) {

    public record Result(String name, String country, String imageUrl,
                         int groupScore, long goodMatchCount, List<Member> members) {}

    public record Member(String username, int score, boolean weatherMatches) {}

    public static GroupResultsJson from(GroupResultsSummary summary) {
        List<Result> results = summary.results().stream()
                .map(r -> new Result(
                        r.destination().getName(),
                        r.destination().getCountry(),
                        r.destination().getImageUrl(),
                        r.groupScore(),
                        r.goodMatchCount(),
                        r.memberScores().stream()
                                .map(m -> new Member(m.user().getUsername(), m.score(), m.weatherMatches()))
                                .toList()))
                .toList();
        return new GroupResultsJson(summary.answeredCount(), summary.memberCount(), results);
    }
}