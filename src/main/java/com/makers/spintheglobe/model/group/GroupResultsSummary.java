package com.makers.spintheglobe.model.group;

import java.util.List;

public record GroupResultsSummary(int answeredCount, int memberCount, List<GroupRecommendation> results) {}