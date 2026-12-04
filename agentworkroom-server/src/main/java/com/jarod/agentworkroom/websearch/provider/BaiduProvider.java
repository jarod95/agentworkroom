package com.jarod.agentworkroom.websearch.provider;

import com.jarod.agentworkroom.config.WebSearchProperties;
import com.jarod.agentworkroom.websearch.service.SearchResult;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class BaiduProvider extends AbstractHtmlSearchProvider {
    public BaiduProvider(WebSearchProperties properties) { super(properties); }

    @Override public String name() { return "baidu"; }

    @Override
    public List<SearchResult> search(String query, int limit) throws Exception {
        String url = "https://www.baidu.com/s?wd="
                + URLEncoder.encode(query, StandardCharsets.UTF_8);
        Document doc = get(url);
        Elements blocks = doc.select("div.result, div.c-container");
        List<SearchResult> results = new ArrayList<>();
        for (Element block : blocks) {
            Element a = block.selectFirst("h3 a");
            if (a == null) continue;
            String href = a.absUrl("href");
            String title = a.text();
            Element p = block.selectFirst(".c-abstract, .content-right_8Zs40, .c-span-last");
            if (p == null) p = block.selectFirst("div[class*=content]");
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
