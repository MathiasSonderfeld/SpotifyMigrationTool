package eu.sonderfeld.spotifymigration.endpoint.exception;

import lombok.Getter;

@Getter
public class RateLimitException extends RuntimeException {
    private final int retryAfterSeconds;

    public RateLimitException(int retryAfterSeconds) {
        super("Spotify rate limit hit, retry after " + retryAfterSeconds + " seconds");
        this.retryAfterSeconds = retryAfterSeconds;
    }
}
