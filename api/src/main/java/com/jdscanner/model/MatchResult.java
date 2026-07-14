package com.jdscanner.model;

import java.util.List;

public record MatchResult(
    String requestHash,
    double score,
    List<String> matchedSkills,
    List<String> missingSkills
) {}
