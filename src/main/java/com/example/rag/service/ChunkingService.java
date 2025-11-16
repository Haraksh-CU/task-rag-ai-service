package com.example.rag.service;

import org.springframework.stereotype.Service;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ChunkingService {

    /**
     * Create chunks by sentences while respecting maxWords per chunk and overlap.
     * Good default: maxWords=220, overlap=40
     */
    public List<String> chunkText(String text, int maxWords, int overlapWords) {
        List<String> sentences = splitIntoSentences(text);
        List<String> chunks = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        int currentWords = 0;
        for (String s : sentences) {
            int w = countWords(s);
            if (currentWords + w > maxWords && currentWords > 0) {
                chunks.add(current.toString().trim());
                // overlap
                String overlap = lastNWords(current.toString(), Math.min(overlapWords, currentWords));
                current = new StringBuilder(overlap.isEmpty() ? "" : overlap + " ");
                currentWords = countWords(current.toString());
            }
            current.append(s).append(" ");
            currentWords += w;
        }
        if (currentWords > 0) chunks.add(current.toString().trim());
        return chunks;
    }

    private List<String> splitIntoSentences(String text) {
        List<String> sentences = new ArrayList<>();
        BreakIterator bi = BreakIterator.getSentenceInstance(Locale.ENGLISH);
        bi.setText(text);
        int start = bi.first();
        for (int end = bi.next(); end != BreakIterator.DONE; start = end, end = bi.next()) {
            String s = text.substring(start, end).trim();
            if (!s.isEmpty()) sentences.add(s);
        }
        return sentences;
    }

    private int countWords(String s) {
        if (s == null || s.isBlank()) return 0;
        return s.trim().split("\\s+").length;
    }

    private String lastNWords(String s, int n) {
        if (s == null || s.isBlank()) return "";
        String[] words = s.trim().split("\\s+");
        int start = Math.max(0, words.length - n);
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < words.length; i++) sb.append(words[i]).append(" ");
        return sb.toString().trim();
    }
}
