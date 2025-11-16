package com.example.rag.client;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class OllamaClient {

    @Value("${ollama.base-url}")
    private String baseUrl;

    @Value("${ollama.model}")
    private String modelName;

    private WebClient client;

    @PostConstruct
    public void init() {
        this.client = WebClient.create(baseUrl);
    }

    public String generate(String prompt) {
        Map<String,Object> payload = Map.of("model", modelName, "prompt", prompt,"max_tokens", 500);
        StringBuilder fullAnswer = new StringBuilder();

        Flux<Map> responseFlux = client.post()
                .uri("/api/generate")
                .bodyValue(payload)
                .retrieve()
                .bodyToFlux(Map.class);
        responseFlux
                .takeUntil(resp -> Boolean.TRUE.equals(resp.get("done")))
                .toStream()
                .forEach(resp -> {
                    Object chunk = resp.get("response");
                    if (chunk != null) fullAnswer.append(chunk.toString());
                });

        return fullAnswer.toString();
    }


    public Flux<String> generateStream(String prompt) {
        Map<String, Object> payload = Map.of(
                "model", modelName,
                "prompt", prompt,
                "stream", true,
                "max_tokens", 500
        );

        return client.post()
                .uri("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .bodyToFlux(Map.class)
                .takeUntil(resp -> Boolean.TRUE.equals(resp.get("done")))
                .map(resp -> {
                    Object chunk = resp.get("response");
                    return chunk != null ? chunk.toString() : "";
                })
                .filter(chunk -> !chunk.isBlank());
    }
}