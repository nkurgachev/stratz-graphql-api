package com.batrobot.stratz.client.exception;

import com.batrobot.stratz.client.exception.base.StratzApiException;

/**
 * Thrown when Stratz API returns HTTP 401 Unauthorized.
 * Indicates missing or invalid API token.
 */
public class StratzAuthException extends StratzApiException {

    public StratzAuthException(String message) {
        super(message);
    }

    public StratzAuthException(String message, Throwable cause) {
        super(message, cause);
    }
}
