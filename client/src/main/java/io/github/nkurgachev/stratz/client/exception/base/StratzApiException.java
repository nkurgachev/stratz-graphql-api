package io.github.nkurgachev.stratz.client.exception.base;

import io.github.nkurgachev.stratz.client.exception.StratzAuthException;
import io.github.nkurgachev.stratz.client.exception.StratzGraphQLException;
import io.github.nkurgachev.stratz.client.exception.StratzRateLimitException;
import io.github.nkurgachev.stratz.client.exception.StratzServerException;

/**
 * Base exception for Stratz GraphQL API errors.
 *
 * Subclasses represent specific failure categories:
 * - {@link StratzAuthException} — authentication failures (401)
 * - {@link StratzRateLimitException} — rate limiting (429)
 * - {@link StratzServerException} — server-side errors (5xx)
 * - {@link StratzGraphQLException} — GraphQL-level errors in response body
 */
public class StratzApiException extends RuntimeException {

    public StratzApiException(String message) {
        super(message);
    }

    public StratzApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
