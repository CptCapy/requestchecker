package io.github.cptcapy.requestchecker.service;

import io.github.cptcapy.requestchecker.api.dto.UrlCheckResult;
import io.github.cptcapy.requestchecker.exception.InvalidTargetUrlException;
import io.github.cptcapy.requestchecker.infrastructure.UrlProbe;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates URL validation, HTTP probing, and result mapping.
 */
@Service
public class UrlCheckService {

    private final UrlSafetyValidator validator;
    private final UrlProbe probe;

    /**
     * Creates the service with its validator and HTTP probe.
     */
    public UrlCheckService(UrlSafetyValidator validator, UrlProbe probe) {
        this.validator = validator;
        this.probe = probe;
    }

    /**
     * Checks each URL independently so one failure does not stop the batch.
     */
    public List<UrlCheckResult> check(List<String> urls) {
        List<UrlCheckResult> results = new ArrayList<>(urls.size());
        for (String url : urls) {
            results.add(checkOne(url));
        }
        return List.copyOf(results);
    }

    /**
     * Validates and probes one URL, converting expected failures into result data.
     */
    private UrlCheckResult checkOne(String url) {
        try {
            URI uri = validator.validate(url);
            int statusCode = probe.fetchStatus(uri);
            return new UrlCheckResult(url, statusCode >= 200 && statusCode < 400, statusCode, null);
        } catch (InvalidTargetUrlException exception) {
            return new UrlCheckResult(url, false, null, exception.getMessage());
        } catch (Exception _) {
            return new UrlCheckResult(url, false, null, "The target could not be reached");
        }
    }
}
