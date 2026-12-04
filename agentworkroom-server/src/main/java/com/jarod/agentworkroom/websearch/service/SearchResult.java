package com.jarod.agentworkroom.websearch.service;

public record SearchResult(
        String title,
        String url,
        String snippet,
        String source,
        int sourceRank,
        double score
) {
}
