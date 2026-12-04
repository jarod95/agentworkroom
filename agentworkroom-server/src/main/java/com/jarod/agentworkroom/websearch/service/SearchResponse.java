package com.jarod.agentworkroom.websearch.service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record SearchResponse(
        String query,
        int total,
        List<SearchResult> results,
        Map<String, String> providerErrors,
        Instant timestamp
) {
}
