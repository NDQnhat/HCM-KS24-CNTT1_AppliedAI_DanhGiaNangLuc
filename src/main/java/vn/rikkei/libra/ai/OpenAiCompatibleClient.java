package vn.rikkei.libra.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import vn.rikkei.libra.common.BusinessException;

@Component
public class OpenAiCompatibleClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String baseUrl;
    private final String apiKey;
    private final String model;

    public OpenAiCompatibleClient(RestTemplate llmRestTemplate,
                                  ObjectMapper objectMapper,
                                  @Value("${llm.base-url}") String baseUrl,
                                  @Value("${llm.api-key:}") String apiKey,
                                  @Value("${llm.model}") String model) {
        this.restTemplate = llmRestTemplate;
        this.objectMapper = objectMapper;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.model = model;
    }

    public String complete(String systemPrompt, String userPrompt) {
        if (apiKey.isBlank()) {
            throw unavailable();
        }

        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("model", model);
        ArrayNode messages = payload.putArray("messages");
        messages.addObject().put("role", "system").put("content", systemPrompt);
        messages.addObject().put("role", "user").put("content", userPrompt);
        payload.set("response_format", objectMapper.createObjectNode().put("type", "json_object"));

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));

        ResponseEntity<String> response;
        try {
            String url = baseUrl.replaceAll("/+$", "") + "/chat/completions";
            response = restTemplate.exchange(url, HttpMethod.POST,
                    new HttpEntity<>(payload, headers), String.class);
        } catch (RestClientException ex) {
            throw unavailable();
        }

        return extractContent(response.getBody());
    }

    private String extractContent(String responseBody) {
        if (responseBody == null) {
            throw new InvalidAiOutputException();
        }
        try {
            JsonNode envelope = objectMapper.readTree(responseBody);
            JsonNode content = envelope == null ? null
                    : envelope.path("choices").path(0).path("message").path("content");
            if (content == null || !content.isTextual()) {
                throw new InvalidAiOutputException();
            }
            return content.asText();
        } catch (JsonProcessingException ex) {
            throw new InvalidAiOutputException();
        }
    }

    private BusinessException unavailable() {
        return new BusinessException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "AI_UNAVAILABLE",
                "Dịch vụ gợi ý sách hiện không khả dụng");
    }
}
