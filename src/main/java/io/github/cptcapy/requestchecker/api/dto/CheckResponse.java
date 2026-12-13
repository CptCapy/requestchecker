package io.github.cptcapy.requestchecker.api.dto;

import java.util.List;

/**
 * Wraps all URL check results.
 */
public record CheckResponse(List<UrlCheckResult> results) {
}
