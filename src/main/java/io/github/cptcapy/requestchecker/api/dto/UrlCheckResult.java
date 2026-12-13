package io.github.cptcapy.requestchecker.api.dto;

/**
 * Describes the outcome of checking one URL.
 */
public record UrlCheckResult(
        String url,
        boolean reachable,
        Integer statusCode,
        String error
) {
}
