package io.github.cptcapy.requestchecker.infrastructure;

import java.net.URI;

/**
 * Performs the actual HTTP request for a validated URL.
 */
public interface UrlProbe {

    /**
     * Returns the HTTP status code received from the target.
     */
    int fetchStatus(URI uri) throws Exception;
}
