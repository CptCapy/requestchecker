package io.github.cptcapy.requestchecker.infrastructure.http;

import io.github.cptcapy.requestchecker.infrastructure.UrlProbe;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Checks URLs with the JDK HTTP client without following redirects.
 */
@Component
public class JdkHttpUrlProbe implements UrlProbe {

    private final HttpClient client;
    private final Duration requestTimeout;

    /**
     * Creates the HTTP client with configurable connection and request timeouts.
     */
    public JdkHttpUrlProbe(@Value("${request-checker.connect-timeout:3s}") Duration connectTimeout,
                           @Value("${request-checker.request-timeout:5s}") Duration requestTimeout) {

        this.client = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        this.requestTimeout = requestTimeout;
    }

    /**
     * Sends HEAD first and falls back to GET when the server does not support HEAD.
     */
    @Override
    public int fetchStatus(URI uri) throws Exception {
        HttpRequest headRequest = HttpRequest.newBuilder(uri)
                .timeout(requestTimeout)
                .header("User-Agent", "RequestChecker/1.0")
                .method("HEAD", HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<Void> response = client.send(headRequest, HttpResponse.BodyHandlers.discarding());
        if (response.statusCode() == 405 || response.statusCode() == 501) {
            HttpRequest getRequest = HttpRequest.newBuilder(uri)
                    .timeout(requestTimeout)
                    .header("User-Agent", "RequestChecker/1.0")
                    .GET()
                    .build();
            response = client.send(getRequest, HttpResponse.BodyHandlers.discarding());
        }
        return response.statusCode();
    }
}
