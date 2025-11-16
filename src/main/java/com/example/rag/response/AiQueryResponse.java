package com.example.rag.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiQueryResponse {
    private String summary;
    private List<String> actionPlan;
    private List<String> risks;
    private String deadlineSuggestion;
    private List<String> nextSteps;
    private String other;
    private String answer;
}