package com.batrobot.stratz.client.exception;

import com.batrobot.stratz.client.exception.base.StratzApiException;

/**
 * Thrown when Stratz API returns a successful HTTP response
 * but the GraphQL response body contains an "errors" field.
 */
public class StratzGraphQLException extends StratzApiException {

    public StratzGraphQLException(String message) {
        super(message);
    }

    public StratzGraphQLException(String message, Throwable cause) {
        super(message, cause);
    }
}
