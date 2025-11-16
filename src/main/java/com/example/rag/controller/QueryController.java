package com.example.rag.controller;

import com.example.rag.service.RagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class QueryController {

    private final RagService ragService;

    @PostMapping("/ask")
    public ResponseEntity<Map<String,String>> ask(@RequestBody Map<String,String> body) {
        String query = body.get("query");
        String answer = ragService.answer(query);
        return ResponseEntity.ok(Map.of("answer", answer));
    }
}
