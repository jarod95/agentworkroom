package com.jarod.agentworkroom.websearch.service;

import com.jarod.agentworkroom.websearch.provider.ProviderAccessException;
import com.jarod.agentworkroom.config.WebSearchProperties;

import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Callable;

/**
 * 每个 Provider 独立的滑动窗口限流器。
 * reserveDelayMillis 只计算预约时间，不 sleep；等待由 CompletableFuture.delayedExecutor 承担。
 */
@Component
public class ProviderRateLimiter {
    private final WebSearchProperties properties;
    private final Map<String, State> states = new ConcurrentHashMap<>();

    public ProviderRateLimiter(WebSearchProperties properties) {
        this.properties = properties;
    }

    public long reserveDelayMillis(String provider) {
    	WebSearchProperties.ProviderRate cfg = config(provider);
        State state = state(provider, cfg);
        synchronized (state) {
            long now = System.currentTimeMillis();
            while (!state.reservations.isEmpty()
                    && state.reservations.peekFirst() <= now - cfg.getWindowMs()) {
                state.reservations.removeFirst();
            }

            long scheduled = Math.max(now, Math.max(state.nextAllowedAt, state.pausedUntil));
            if (state.reservations.size() >= Math.max(1, cfg.getMaxRequests())) {
                scheduled = Math.max(scheduled,
                        state.reservations.peekFirst() + Math.max(1, cfg.getWindowMs()));
            }
            long jitter = cfg.getJitterMs() <= 0 ? 0
                    : ThreadLocalRandom.current().nextLong(cfg.getJitterMs() + 1);
            scheduled += jitter;
            state.nextAllowedAt = scheduled + Math.max(0, cfg.getMinIntervalMs());
            state.reservations.addLast(scheduled);
            return Math.max(0, scheduled - now);
        }
    }

    public boolean tryAcquire(String provider) {
        State state = state(provider, config(provider));
        return state.permits.tryAcquire();
    }

    public void release(String provider) {
        state(provider, config(provider)).permits.release();
    }

    public void onFailure(String provider, ProviderAccessException error) {
    	WebSearchProperties.ProviderRate cfg = config(provider);
        State state = state(provider, cfg);
        long cooldown = 0;
        if (error.isCaptcha()) cooldown = cfg.getCaptchaCooldownMs();
        else if (error.getStatusCode() == 429) cooldown = Math.max(cfg.getCooldown429Ms(), error.getRetryAfterMs());
        else if (error.getStatusCode() == 403) cooldown = cfg.getCooldown403Ms();
        else if (error.getStatusCode() == 503 || error.getStatusCode() >= 500) cooldown = cfg.getCooldown503Ms();
        if (cooldown <= 0) return;
        synchronized (state) {
            state.pausedUntil = Math.max(state.pausedUntil, System.currentTimeMillis() + cooldown);
        }
    }

    public long pausedForMillis(String provider) {
        State state = state(provider, config(provider));
        synchronized (state) {
            return Math.max(0, state.pausedUntil - System.currentTimeMillis());
        }
    }

    private WebSearchProperties.ProviderRate config(String provider) {
    	WebSearchProperties.ProviderRate cfg = properties.getRateLimits().get(provider);
        return cfg == null ? new WebSearchProperties.ProviderRate() : cfg;
    }

    private State state(String provider, WebSearchProperties.ProviderRate cfg) {
        return states.computeIfAbsent(provider,
                key -> new State(Math.max(1, cfg.getMaxConcurrent())));
    }

    private static final class State {
        private final Deque<Long> reservations = new ArrayDeque<>();
        private final Semaphore permits;
        private long nextAllowedAt;
        private long pausedUntil;
        private State(int maxConcurrent) { this.permits = new Semaphore(maxConcurrent, true); }
    }
}
