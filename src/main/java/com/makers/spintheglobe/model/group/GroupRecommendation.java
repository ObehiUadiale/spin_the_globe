package com.makers.spintheglobe.model.group;

import com.makers.spintheglobe.model.Destination;

import java.util.List;

public record GroupRecommendation(Destination destination, int groupScore, List<MemberScore> memberScores) {

    public static final int GOOD_MATCH = 60;

    /** How many members rate this destination 60% or more. */
    public long goodMatchCount() {
        return memberScores.stream().filter(m -> m.score() >= GOOD_MATCH).count();
    }
}