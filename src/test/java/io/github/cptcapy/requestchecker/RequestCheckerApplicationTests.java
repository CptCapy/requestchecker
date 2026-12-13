package io.github.cptcapy.requestchecker;

import io.github.cptcapy.requestchecker.infrastructure.UrlProbe;
import io.github.cptcapy.requestchecker.service.UrlSafetyValidator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RequestCheckerApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UrlSafetyValidator validator;

    @MockitoBean
    private UrlProbe probe;

    @Test
    void healthEndpointReturnsUp() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void checkEndpointReturnsStatusForSubmittedUrl() throws Exception {
        URI uri = URI.create("https://example.com");
        when(validator.validate(uri.toString())).thenReturn(uri);
        when(probe.fetchStatus(uri)).thenReturn(200);

        mockMvc.perform(post("/api/v1/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"urls\":[\"https://example.com\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].url").value("https://example.com"))
                .andExpect(jsonPath("$.results[0].reachable").value(true))
                .andExpect(jsonPath("$.results[0].statusCode").value(200));
    }

    @Test
    void checkEndpointValidatesRequestBody() throws Exception {
        mockMvc.perform(post("/api/v1/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"urls\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void checkEndpointRejectsMoreThanFiftyUrls() throws Exception {
        String urls = java.util.stream.IntStream.range(0, 51)
                .mapToObj(index -> "\"https://example" + index + ".com\"")
                .collect(java.util.stream.Collectors.joining(","));

        mockMvc.perform(post("/api/v1/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"urls\":[" + urls + "]}"))
                .andExpect(status().isBadRequest());
    }
}
