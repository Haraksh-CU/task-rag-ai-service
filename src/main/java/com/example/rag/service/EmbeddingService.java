package com.example.rag.service;

import com.example.rag.client.EmbedClient;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class EmbeddingService {
    private final EmbedClient embedClient;
    public float[] embed(String text) {
        List<Double> doubles = embedClient.embed(text);
        return toFloatArray(doubles);
    }

    public List<float[]> embedBatch(List<String> texts) {
         return embedClient.embedBatch(texts).stream()
                .map(this::toFloatArray)
                .collect(Collectors.toList());
    }

    private float[] toFloatArray(List<Double> doubles) {
        if (doubles == null || doubles.isEmpty()) {
            return new float[0]; // or throw
        }
        float[] floats = new float[doubles.size()];
        for (int i = 0; i < doubles.size(); i++) {
            floats[i] = doubles.get(i).floatValue();
        }
        return floats;
    }
}
