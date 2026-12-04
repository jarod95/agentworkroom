package com.jarod.agentworkroom.websearch.service;

import java.util.List;

public record SearchRequest(String query, int limit, List<String> providers) {
}
