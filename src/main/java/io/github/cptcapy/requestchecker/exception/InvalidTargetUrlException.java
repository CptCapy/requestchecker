package io.github.cptcapy.requestchecker.exception;

/**
 * Signals that a URL is invalid or points to a protected network address.
 */
public class InvalidTargetUrlException extends RuntimeException {

    /**
     * Creates an exception with a safe, user-facing validation message.
     */
    public InvalidTargetUrlException(String message) {
        super(message);
    }
}
