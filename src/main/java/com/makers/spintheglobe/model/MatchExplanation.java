package com.makers.spintheglobe.model;

import java.util.List;

public record MatchExplanation(List<String> reasons, List<String> negatives) {}