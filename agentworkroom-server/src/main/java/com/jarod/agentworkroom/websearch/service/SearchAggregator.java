package com.jarod.agentworkroom.websearch.service;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.*;

@Component
public class SearchAggregator {
    /**
     * URL 归一化后去重；同一 URL 多个来源命中时保留排名更靠前的结果，
     * 并将多个来源合并到 source 字段。
     */
    public List<SearchResult> aggregate(List<SearchResult> input, int limit) {
        Map<String, SearchResult> unique = new LinkedHashMap<>();
        for (SearchResult item : input) {
            String key = normalize(item.url());
            if (key.isBlank()) continue;
            SearchResult existing = unique.get(key);
            double score = 1.0 / (60 + Math.max(1, item.sourceRank()));
            if (existing == null) {
                unique.put(key, new SearchResult(item.title(), item.url(), item.snippet(),
                        item.source(), item.sourceRank(), score));
            } else {
                String sources = existing.source().contains(item.source())
                        ? existing.source() : existing.source() + "," + item.source();
                String snippet = existing.snippet().length() >= item.snippet().length()
                        ? existing.snippet() : item.snippet();
                unique.put(key, new SearchResult(existing.title(), existing.url(), snippet,
                        sources, Math.min(existing.sourceRank(), item.sourceRank()),
                        existing.score() + score));
            }
        }
        return unique.values().stream()
                .sorted(Comparator.comparingDouble(SearchResult::score).reversed())
                .limit(limit)
                .toList();
    }

    private String normalize(String raw) {
        try {
            URI uri = URI.create(raw.trim()).normalize();
            String host = uri.getHost();
            if (host == null) return "";
            String path = uri.getPath() == null ? "" : uri.getPath();
            return (uri.getScheme() == null ? "https" : uri.getScheme().toLowerCase())
                    + "://" + host.toLowerCase() + path;
        } catch (Exception e) {
            return "";
        }
    }
}
