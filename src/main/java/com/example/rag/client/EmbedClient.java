package com.example.rag.client;

import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class EmbedClient {

    private final WebClient webClient;

    public EmbedClient(@Value("${embedding.service-url:http://localhost:8001}") String baseUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * Single text embedding using /embed endpoint.
     */
    public List<Double> embed(String text) {
        try {
            Mono<EmbedResponse> mono = webClient.post()
                    .uri("/embed")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(TextRequest.builder().text(text).build())
                    .retrieve()
                    .bodyToMono(EmbedResponse.class)
                    .timeout(Duration.ofSeconds(15));

            EmbedResponse resp = mono.block();
            if (resp == null || resp.getEmbedding() == null) {
                log.warn("Empty embedding response for text: {}", text);
                return Collections.emptyList();
            }
            return resp.getEmbedding();
        } catch (WebClientResponseException ex) {
            log.error("Embedding service error ({}): {}", ex.getStatusCode(), ex.getResponseBodyAsString());
        } catch (Exception ex) {
            log.error("Error calling embedding service: {}", ex.getMessage(), ex);
        }
        return Collections.emptyList();
    }

    /**
     * Batch embedding using /embed_batch endpoint.
     * Accepts a list of texts, returns list of embeddings in same order.
     */
    public List<List<Double>> embedBatch(List<String> texts) {
        if (texts == null || texts.isEmpty()) return Collections.emptyList();

        try {
            Mono<BatchResponse> mono = webClient.post()
                    .uri("/embed_batch")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of("texts", texts))
                    .retrieve()
                    .bodyToMono(BatchResponse.class)
                    .timeout(Duration.ofSeconds(30));

            BatchResponse resp = mono.block();
            if (resp == null || resp.getEmbeddings() == null) {
                log.warn("Empty batch embedding response for texts size: {}", texts.size());
                return Collections.emptyList();
            }
            return resp.getEmbeddings();
        } catch (WebClientResponseException ex) {
            log.error("Batch embedding service error ({}): {}", ex.getStatusCode(), ex.getResponseBodyAsString());
        } catch (Exception ex) {
            log.error("Error calling batch embedding service: {}", ex.getMessage(), ex);
        }

        return Collections.emptyList();
    }

    /* -------------------- Inner DTO classes -------------------- */

    @Data
    @Builder
    public static class TextRequest {
        private final String text;
    }

    @Data
    public static class EmbedResponse {
        private List<Double> embedding;
    }

    @Data
    public static class BatchResponse {
        private List<List<Double>> embeddings;
    }
}
