package com.jarod.agentworkroom.websearch.provider;

public class ProviderAccessException extends Exception {
    private final int statusCode;
    private final long retryAfterMs;
    private final boolean captcha;

    public ProviderAccessException(String message, int statusCode, long retryAfterMs, boolean captcha) {
        super(message);
        this.statusCode = statusCode;
        this.retryAfterMs = retryAfterMs;
        this.captcha = captcha;
    }
    public int getStatusCode() { return statusCode; }
    public long getRetryAfterMs() { return retryAfterMs; }
    public boolean isCaptcha() { return captcha; }
}
