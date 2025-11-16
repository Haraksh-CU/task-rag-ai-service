package com.example.rag.controller;

import com.example.rag.request.AiQueryRequest;
import com.example.rag.response.AiQueryResponse;
import com.example.rag.service.RagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/tasks/ai")
@RequiredArgsConstructor
public class MindController {

    private final RagService ragService;

    @PostMapping("/{taskId}")
    public ResponseEntity<AiQueryResponse> orchestrate(@PathVariable Long taskId, @RequestBody AiQueryRequest query) {
        return ResponseEntity.ok(ragService.processTask(query.getQuery(), taskId));
    }


    @GetMapping(value = "/stream/{taskId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamTaskResponse(
            @PathVariable Long taskId,
            @RequestParam String query
    ) {
        return ragService.streamStructuredResponse(taskId, query);
    }
}
