package com.makers.spintheglobe.model.group;

import com.makers.spintheglobe.model.Destination;

import java.util.List;

public record GroupRecommendation(Destination destination, int groupScore, List<MemberScore> memberScores) {}