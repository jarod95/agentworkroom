package com.jarod.agentworkroom.websearch.provider;

import com.jarod.agentworkroom.config.WebSearchProperties;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/** HTML Provider 公共 HTTP 能力：识别限流响应并保留 Retry-After。 */
public abstract class AbstractHtmlSearchProvider implements SearchProvider {
    protected final WebSearchProperties properties;

    protected AbstractHtmlSearchProvider(WebSearchProperties properties) {
        this.properties = properties;
    }

    protected Document get(String url) throws Exception {
        Connection connection = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (compatible; JavaWebSearch/1.0; +https://example.invalid/search-info)")
                .header("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8")
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .timeout(properties.getTimeoutMs())
                .followRedirects(true)
                .ignoreHttpErrors(true);

        WebSearchProperties.Proxy p = properties.getProxy();
        if (p.isEnabled()) {
            connection.proxy(new Proxy(Proxy.Type.HTTP,
                    new InetSocketAddress(p.getHost(), p.getPort())));
        }

        Connection.Response response = connection.execute();
        int status = response.statusCode();
        long retryAfter = parseRetryAfter(response.header("Retry-After"));
        if (status == 429 || status == 403 || status == 503 || status >= 500) {
            throw new ProviderAccessException("Provider returned HTTP " + status,
                    status, retryAfter, false);
        }

        Document doc = response.parse();
        String bodyText = doc.text().toLowerCase();
        if (looksLikeChallenge(bodyText)) {
            throw new ProviderAccessException("Search page appears to require verification",
                    status, 0, true);
        }
        return doc;
    }

    private boolean looksLikeChallenge(String text) {
        return text.contains("captcha")
                || text.contains("verify you are human")
                || text.contains("unusual traffic")
                || text.contains("安全验证")
                || text.contains("访问过于频繁");
    }

    private long parseRetryAfter(String value) {
        if (value == null || value.isBlank()) return 0;
        try {
            return Math.max(0, Long.parseLong(value.trim())) * 1000L;
        } catch (NumberFormatException ignored) {
            try {
                return Math.max(0, ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME)
                        .toInstant().toEpochMilli() - System.currentTimeMillis());
            } catch (Exception ignoredAgain) {
                return 0;
            }
        }
    }
}
