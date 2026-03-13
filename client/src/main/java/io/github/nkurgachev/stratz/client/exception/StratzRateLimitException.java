package io.github.nkurgachev.stratz.client.exception;

import io.github.nkurgachev.stratz.client.exception.base.StratzApiException;

/**
 * Thrown when Stratz API returns HTTP 429 Too Many Requests.
 * Indicates API rate limit has been exceeded.
 */
public class StratzRateLimitException extends StratzApiException {

    public StratzRateLimitException(String message) {
        super(message);
    }

    public StratzRateLimitException(String message, Throwable cause) {
        super(message, cause);
    }
}
