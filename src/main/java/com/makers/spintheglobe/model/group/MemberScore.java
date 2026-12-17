package com.makers.spintheglobe.model.group;

import com.makers.spintheglobe.model.User;

public record MemberScore(User user, int score, boolean weatherMatches) {}