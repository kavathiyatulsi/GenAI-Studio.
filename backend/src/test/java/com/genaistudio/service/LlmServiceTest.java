package com.genaistudio.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class LlmServiceTest {
    @Test
    void ollamaRequestUsesChatApiWithoutAuthorizationHeader() {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        LlmService service = new LlmService(restTemplate, new ObjectMapper());
        ReflectionTestUtils.setField(service, "provider", "ollama");
        ReflectionTestUtils.setField(service, "ollamaUrl", "http://localhost:11434/api/chat");
        ReflectionTestUtils.setField(service, "ollamaModel", "llama3.2");

        server.expect(requestTo("http://localhost:11434/api/chat"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(headerDoesNotExist("Authorization"))
                .andRespond(withSuccess("{\"message\":{\"content\":\"Generated locally.\"}}", MediaType.APPLICATION_JSON));

        String output = service.complete("system", "user", Map.of("temperature", 0.4, "maxTokens", 200));

        assertEquals("Generated locally.", output);
        server.verify();
    }
}
