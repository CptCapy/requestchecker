package io.github.cptcapy.requestchecker.service;

import io.github.cptcapy.requestchecker.exception.InvalidTargetUrlException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UrlSafetyValidatorTest {

    private UrlSafetyValidator validator;

    @BeforeEach
    void setUp() {
        validator = new UrlSafetyValidator();
    }

    @Test
    void rejectsNonHttpSchemes() {
        assertThatThrownBy(() -> validator.validate("file:///etc/passwd"))
                .isInstanceOf(InvalidTargetUrlException.class)
                .hasMessageContaining("HTTP and HTTPS");
    }

    @Test
    void rejectsLocalhost() {
        assertThatThrownBy(() -> validator.validate("http://localhost:8080/admin"))
                .isInstanceOf(InvalidTargetUrlException.class)
                .hasMessageContaining("Local network");
    }

    @Test
    void rejectsPrivateIpv4Address() {
        assertThatThrownBy(() -> validator.validate("http://192.168.1.10"))
                .isInstanceOf(InvalidTargetUrlException.class)
                .hasMessageContaining("Local or private");
    }

    @Test
    void rejectsEmbeddedCredentials() {
        assertThatThrownBy(() -> validator.validate("https://user:secret@example.com"))
                .isInstanceOf(InvalidTargetUrlException.class)
                .hasMessageContaining("no user information");
    }

    @Test
    void rejectsMalformedUri() {
        assertThatThrownBy(() -> validator.validate("http://[invalid"))
                .isInstanceOf(InvalidTargetUrlException.class)
                .hasMessageContaining("valid URI");
    }

    @Test
    void normalizesValidPublicUrl() {
        assertThat(validator.validate("http://8.8.8.8/a/../b").getPath()).isEqualTo("/b");
    }
}
