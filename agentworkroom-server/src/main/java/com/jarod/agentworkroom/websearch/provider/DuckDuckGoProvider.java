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

/**
 * DuckDuckGo HTML 入口可能因网络区域或出口 IP 不可用，因此默认关闭。
 * 用户确认网络可达后，可在 application.yml 中启用。
 */
public class DuckDuckGoProvider extends AbstractHtmlSearchProvider {
    public DuckDuckGoProvider(WebSearchProperties properties) { super(properties); }

    @Override public String name() { return "duckduckgo"; }

    @Override
    public List<SearchResult> search(String query, int limit) throws Exception {
        String url = "https://html.duckduckgo.com/html/?q="
                + URLEncoder.encode(query, StandardCharsets.UTF_8);
        Document doc = get(url);
        Elements blocks = doc.select(".result");
        List<SearchResult> results = new ArrayList<>();
        for (Element block : blocks) {
            Element a = block.selectFirst(".result__title a");
            if (a == null) continue;
            String href = a.absUrl("href");
            String title = a.text();
            Element p = block.selectFirst(".result__snippet");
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
