package io.github.cptcapy.requestchecker.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Contains the URLs submitted for checking.
 */
public record CheckRequest(
        @NotEmpty(message = "At least one URL is required")
        @Size(max = 50, message = "A maximum of 50 URLs is allowed")
        List<@NotBlank(message = "URLs must not be blank")
        @Size(max = 2048, message = "URLs must not exceed 2048 characters") String> urls
) {
}
