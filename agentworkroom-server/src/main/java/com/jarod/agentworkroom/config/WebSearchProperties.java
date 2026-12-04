package com.jarod.agentworkroom.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "search")
@Component
public class WebSearchProperties {
    private int timeoutMs = 10000;
    private int parallelism = 6;
    private long maxWaitMs = 30000;
    private Proxy proxy = new Proxy();
    private Providers providers = new Providers();
    private Map<String, ProviderRate> rateLimits = defaultRateLimits();

    private static Map<String, ProviderRate> defaultRateLimits() {
        Map<String, ProviderRate> map = new LinkedHashMap<>();
        // 这些是保守的本地起始值，不代表搜索引擎公布或保证的配额。
        map.put("bing", new ProviderRate(5000, 10, 600000, 1, 1500));
        map.put("baidu", new ProviderRate(8000, 8, 600000, 1, 2000));
        map.put("so360", new ProviderRate(8000, 8, 600000, 1, 2000));
        map.put("duckduckgo", new ProviderRate(10000, 6, 600000, 1, 2500));
        return map;
    }

    public int getTimeoutMs() { return timeoutMs; }
    public void setTimeoutMs(int timeoutMs) { this.timeoutMs = timeoutMs; }
    public int getParallelism() { return parallelism; }
    public void setParallelism(int parallelism) { this.parallelism = parallelism; }
    public long getMaxWaitMs() { return maxWaitMs; }
    public void setMaxWaitMs(long maxWaitMs) { this.maxWaitMs = maxWaitMs; }
    public Proxy getProxy() { return proxy; }
    public void setProxy(Proxy proxy) { this.proxy = proxy; }
    public Providers getProviders() { return providers; }
    public void setProviders(Providers providers) { this.providers = providers; }
    public Map<String, ProviderRate> getRateLimits() { return rateLimits; }
    public void setRateLimits(Map<String, ProviderRate> rateLimits) { this.rateLimits = rateLimits; }

    public static class Proxy {
        private boolean enabled;
        private String host = "127.0.0.1";
        private int port = 7890;
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getHost() { return host; }
        public void setHost(String host) { this.host = host; }
        public int getPort() { return port; }
        public void setPort(int port) { this.port = port; }
    }

    public static class Providers {
        private Toggle bing = new Toggle(true);
        private Toggle baidu = new Toggle(true);
        private Toggle so360 = new Toggle(true);
        private Toggle duckduckgo = new Toggle(false);
        public Toggle getBing() { return bing; }
        public void setBing(Toggle bing) { this.bing = bing; }
        public Toggle getBaidu() { return baidu; }
        public void setBaidu(Toggle baidu) { this.baidu = baidu; }
        public Toggle getSo360() { return so360; }
        public void setSo360(Toggle so360) { this.so360 = so360; }
        public Toggle getDuckduckgo() { return duckduckgo; }
        public void setDuckduckgo(Toggle duckduckgo) { this.duckduckgo = duckduckgo; }
    }

    public static class ProviderRate {
        private long minIntervalMs = 5000;
        private int maxRequests = 10;
        private long windowMs = 600000;
        private int maxConcurrent = 1;
        private long jitterMs = 1500;
        private long cooldown429Ms = 900000;
        private long cooldown403Ms = 1800000;
        private long cooldown503Ms = 120000;
        private long captchaCooldownMs = 1800000;

        public ProviderRate() {}
        public ProviderRate(long minIntervalMs, int maxRequests, long windowMs,
                            int maxConcurrent, long jitterMs) {
            this.minIntervalMs = minIntervalMs;
            this.maxRequests = maxRequests;
            this.windowMs = windowMs;
            this.maxConcurrent = maxConcurrent;
            this.jitterMs = jitterMs;
        }
        public long getMinIntervalMs() { return minIntervalMs; }
        public void setMinIntervalMs(long v) { this.minIntervalMs = v; }
        public int getMaxRequests() { return maxRequests; }
        public void setMaxRequests(int v) { this.maxRequests = v; }
        public long getWindowMs() { return windowMs; }
        public void setWindowMs(long v) { this.windowMs = v; }
        public int getMaxConcurrent() { return maxConcurrent; }
        public void setMaxConcurrent(int v) { this.maxConcurrent = v; }
        public long getJitterMs() { return jitterMs; }
        public void setJitterMs(long v) { this.jitterMs = v; }
        public long getCooldown429Ms() { return cooldown429Ms; }
        public void setCooldown429Ms(long v) { this.cooldown429Ms = v; }
        public long getCooldown403Ms() { return cooldown403Ms; }
        public void setCooldown403Ms(long v) { this.cooldown403Ms = v; }
        public long getCooldown503Ms() { return cooldown503Ms; }
        public void setCooldown503Ms(long v) { this.cooldown503Ms = v; }
        public long getCaptchaCooldownMs() { return captchaCooldownMs; }
        public void setCaptchaCooldownMs(long v) { this.captchaCooldownMs = v; }
    }

    public static class Toggle {
        private boolean enabled;
        public Toggle() {}
        public Toggle(boolean enabled) { this.enabled = enabled; }
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }
}
