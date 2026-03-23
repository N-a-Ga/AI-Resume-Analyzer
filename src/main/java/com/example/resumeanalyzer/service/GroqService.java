package com.example.resumeanalyzer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GroqService {

    @Value("${groq.api.key}")
    private String apiKey;

    private final ObjectMapper mapper = new ObjectMapper();

    public String analyzeResume(String prompt) {

        try {
            String url = "https://api.groq.com/openai/v1/chat/completions";

            RestTemplate restTemplate = new RestTemplate();

            String requestBody = """
                    {
                      "model": "llama-3.1-8b-instant",
                      "messages": [
                        {
                          "role": "user",
                          "content": "%s"
                        }
                      ]
                    }
                    """.formatted(prompt.replace("\"", "\\\""));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, entity, String.class);

            String result = response.getBody();

            // ✅ PROPER JSON PARSING (no leaks ever)
            JsonNode root = mapper.readTree(result);
            String content = root
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();

            String clean = content
                    .replace("\n", "<br>")
                    .replace("\u0026", "&")
                    .replace("<br><br>", "<br>")
                    .replace("- ", "<br>• ")

                    // 🎨 Section styling
                    .replace("Match Score:", "<h3 style='color:#4CAF50;'>Match Score</h3>")
                    .replace("Matched Skills:", "<h3 style='color:#2196F3;'>Matched Skills</h3>")
                    .replace("Missing Skills:", "<h3 style='color:#f44336;'>Missing Skills</h3>")
                    .replace("Recommended Skills to Learn:", "<h3 style='color:#ff9800;'>Recommended Skills</h3>")
                    .replace("Grammar Issues:", "<h3 style='color:#9c27b0;'>Grammar Issues</h3>")
                    .replace("Resume Improvement Suggestions:", "<h3 style='color:#009688;'>Suggestions</h3>");

            return clean;

        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Groq Error: " + e.getMessage();
        }
    }
}