package com.batrobot.stratz.client.exception;

import com.batrobot.stratz.client.exception.base.StratzApiException;

/**
 * Thrown when Stratz API returns HTTP 5xx server errors.
 * Indicates the Stratz service is temporarily unavailable.
 */
public class StratzServerException extends StratzApiException {

    public StratzServerException(String message) {
        super(message);
    }

    public StratzServerException(String message, Throwable cause) {
        super(message, cause);
    }
}
