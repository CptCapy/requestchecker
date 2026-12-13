package io.github.cptcapy.requestchecker.api.controller;

import io.github.cptcapy.requestchecker.api.dto.CheckRequest;
import io.github.cptcapy.requestchecker.api.dto.CheckResponse;
import io.github.cptcapy.requestchecker.service.UrlCheckService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Exposes the URL checking REST API.
 */
@RestController
@RequestMapping("/api/v1")
public class RequestCheckerController {

    private final UrlCheckService urlCheckService;

    /**
     * Creates the controller with its URL checking service.
     */
    public RequestCheckerController(UrlCheckService urlCheckService) {
        this.urlCheckService = urlCheckService;
    }

    /**
     * Checks a single URL provided as a query parameter.
     * <p>
     * Example: GET /api/v1/check?url=https://example.com
     */
    @GetMapping("/check")
    public CheckResponse checkSingle(@RequestParam("url") String url) {
        return new CheckResponse(urlCheckService.check(List.of(url)));
    }

    /**
     * Checks all submitted URLs and returns their individual outcomes.
     */
    @PostMapping("/check")
    public CheckResponse check(@Valid @RequestBody CheckRequest request) {
        return new CheckResponse(urlCheckService.check(request.urls()));
    }

    /**
     * Returns a lightweight application health response.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
