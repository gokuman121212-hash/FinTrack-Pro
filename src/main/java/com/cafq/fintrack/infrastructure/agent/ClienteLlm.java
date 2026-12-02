package com.cafq.fintrack.infrastructure.agent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;
@Component
public class ClienteLlm {
  private final RestTemplate restTemplate = new RestTemplate();
  private final ObjectMapper mapper = new ObjectMapper();
  private final String llmUrl;
  private final String apiKey;
  private final String model;
  public ClienteLlm(
      @Value("${llm.url:http://localhost:11434/v1/chat/completions}") String llmUrl,
      @Value("${llm.api-key:local-dev-key}") String apiKey,
      @Value("${llm.model:qwen2.5-coder:7b}") String model) {
    this.llmUrl = llmUrl;
    this.apiKey = apiKey;
    this.model = model;
  }
  public JsonNode completarConHerramientas(List<Map<String, Object>> messages, List<Map<String, Object>> tools) throws Exception {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    if (apiKey != null && !apiKey.isBlank()) { headers.setBearerAuth(apiKey); }
    Map<String, Object> payload = Map.of("model", model, "messages", messages, "tools", tools, "temperature", 0.2);
    HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(payload), headers);
    ResponseEntity<String> response = restTemplate.exchange(llmUrl, HttpMethod.POST, entity, String.class);
    return mapper.readTree(response.getBody());
  }
}