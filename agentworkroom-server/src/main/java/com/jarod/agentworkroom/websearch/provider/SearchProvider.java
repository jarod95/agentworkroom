package com.jarod.agentworkroom.websearch.provider;

import java.util.List;

import com.jarod.agentworkroom.websearch.service.SearchResult;

public interface SearchProvider {
    String name();
    List<SearchResult> search(String query, int limit) throws Exception;
}
