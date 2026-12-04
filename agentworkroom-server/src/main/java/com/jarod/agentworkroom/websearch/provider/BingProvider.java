package com.jarod.agentworkroom.websearch.provider;

import com.jarod.agentworkroom.websearch.service.SearchResult;
import com.jarod.agentworkroom.config.WebSearchProperties;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class BingProvider extends AbstractHtmlSearchProvider {
    public BingProvider(WebSearchProperties properties) { super(properties); }

    @Override public String name() { return "bing"; }

    @Override
    public List<SearchResult> search(String query, int limit) throws Exception {
        String url = "https://www.bing.com/search?q="
                + URLEncoder.encode(query, StandardCharsets.UTF_8) + "&count=" + limit;
        Document doc = get(url);
        Elements blocks = doc.select("li.b_algo");
        List<SearchResult> results = new ArrayList<>();
        for (Element block : blocks) {
            Element a = block.selectFirst("h2 a");
            if (a == null) continue;
            String href = a.absUrl("href");
            String title = a.text();
            Element p = block.selectFirst(".b_caption p");
            if (p == null) p = block.selectFirst("p");
            String snippet = p == null ? "" : p.text();
            if (!href.isBlank() && !title.isBlank()) {
                results.add(new SearchResult(title, href, snippet, name(),
                        results.size() + 1, 0));
            }
            if (results.size() >= limit) break;
        }
        return results;
    }
}
