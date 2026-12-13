package io.github.cptcapy.requestchecker.service;

import io.github.cptcapy.requestchecker.api.dto.UrlCheckResult;
import io.github.cptcapy.requestchecker.exception.InvalidTargetUrlException;
import io.github.cptcapy.requestchecker.infrastructure.UrlProbe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UrlCheckServiceTest {

    @Mock
    private UrlSafetyValidator validator;

    @Mock
    private UrlProbe probe;

    private UrlCheckService service;

    @BeforeEach
    void setUp() {
        service = new UrlCheckService(validator, probe);
    }

    @Test
    void returnsSuccessfulStatusForReachableUrl() throws Exception {
        URI uri = URI.create("https://example.com");
        when(validator.validate("https://example.com")).thenReturn(uri);
        when(probe.fetchStatus(uri)).thenReturn(200);

        List<UrlCheckResult> results = service.check(List.of("https://example.com"));

        assertThat(results).containsExactly(new UrlCheckResult("https://example.com", true, 200, null));
    }

    @Test
    void treatsClientAndServerErrorsAsUnreachable() throws Exception {
        URI uri = URI.create("https://example.com/missing");
        when(validator.validate(uri.toString())).thenReturn(uri);
        when(probe.fetchStatus(uri)).thenReturn(404);

        UrlCheckResult result = service.check(List.of(uri.toString())).getFirst();

        assertThat(result.reachable()).isFalse();
        assertThat(result.statusCode()).isEqualTo(404);
    }

    @Test
    void keepsProcessingAfterInvalidUrl() throws Exception {
        URI validUri = URI.create("https://example.com");
        when(validator.validate("bad-url")).thenThrow(new InvalidTargetUrlException("Invalid URL"));
        when(validator.validate(validUri.toString())).thenReturn(validUri);
        when(probe.fetchStatus(validUri)).thenReturn(204);

        List<UrlCheckResult> results = service.check(List.of("bad-url", validUri.toString()));

        assertThat(results).hasSize(2);
        assertThat(results.getFirst().error()).isEqualTo("Invalid URL");
        assertThat(results.getLast().statusCode()).isEqualTo(204);
    }

    @Test
    void hidesTechnicalDetailsWhenRequestFails() throws Exception {
        URI uri = URI.create("https://example.com");
        when(validator.validate(uri.toString())).thenReturn(uri);
        when(probe.fetchStatus(uri)).thenThrow(new IllegalStateException("internal detail"));

        UrlCheckResult result = service.check(List.of(uri.toString())).getFirst();

        assertThat(result.reachable()).isFalse();
        assertThat(result.statusCode()).isNull();
        assertThat(result.error()).isEqualTo("The target could not be reached");
    }

    @Test
    void doesNotCallProbeForRejectedTarget() {
        when(validator.validate("http://localhost")).thenThrow(new InvalidTargetUrlException("Blocked"));

        service.check(List.of("http://localhost"));

        verifyNoInteractions(probe);
    }
}
