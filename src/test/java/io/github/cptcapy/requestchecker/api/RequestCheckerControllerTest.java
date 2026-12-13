package io.github.cptcapy.requestchecker.api;

import io.github.cptcapy.requestchecker.api.controller.RequestCheckerController;
import io.github.cptcapy.requestchecker.api.dto.UrlCheckResult;
import io.github.cptcapy.requestchecker.service.UrlCheckService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests the HTTP contract exposed by the request checker controller.
 */
@WebMvcTest(RequestCheckerController.class)
class RequestCheckerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UrlCheckService urlCheckService;

    @Test
    void getCheckEndpointChecksOneUrl() throws Exception {
        String url = "https://example.com";
        UrlCheckResult result = new UrlCheckResult(url, true, 200, null);
        when(urlCheckService.check(List.of(url))).thenReturn(List.of(result));

        mockMvc.perform(get("/api/v1/check").param("url", url))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].url").value(url))
                .andExpect(jsonPath("$.results[0].reachable").value(true))
                .andExpect(jsonPath("$.results[0].statusCode").value(200));

        verify(urlCheckService).check(List.of(url));
    }

    @Test
    void getCheckEndpointRequiresUrlParameter() throws Exception {
        mockMvc.perform(get("/api/v1/check"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postCheckEndpointChecksSubmittedUrls() throws Exception {
        String url = "https://example.com";
        UrlCheckResult result = new UrlCheckResult(url, true, 200, null);
        when(urlCheckService.check(List.of(url))).thenReturn(List.of(result));

        mockMvc.perform(post("/api/v1/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"urls\":[\"https://example.com\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].url").value(url))
                .andExpect(jsonPath("$.results[0].reachable").value(true))
                .andExpect(jsonPath("$.results[0].statusCode").value(200));
    }

    @Test
    void postCheckEndpointRejectsEmptyUrlList() throws Exception {
        mockMvc.perform(post("/api/v1/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"urls\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void healthEndpointReturnsUp() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
