package com.jdscanner.service;

import com.jdscanner.model.MatchResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

@Service
public class MatchService {

    @Value("${keyword.engine.url:http://keyword-engine:3001}")
    private String keywordEngineUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public MatchResult match(String resumeText, String jdText) throws Exception {
        String hash = sha256(resumeText + jdText);

        List<String> resumeKeywords = fetchKeywords(resumeText);
        List<String> jdKeywords = fetchKeywords(jdText);

        Set<String> resumeSet = new HashSet<>(resumeKeywords);
        Set<String> jdSet = new HashSet<>(jdKeywords);

        List<String> matched = jdKeywords.stream().filter(resumeSet::contains).toList();
        List<String> missing = jdKeywords.stream().filter(k -> !resumeSet.contains(k)).toList();

        double score = jdSet.isEmpty() ? 0.0 : (double) matched.size() / jdSet.size() * 100;

        return new MatchResult(hash, Math.round(score * 100.0) / 100.0, matched, missing);
    }

    @SuppressWarnings("unchecked")
    private List<String> fetchKeywords(String text) {
        Map<String, Object> body = Map.of("text", text, "top_n", 30);
        Map<String, Object> response = restTemplate.postForObject(
            keywordEngineUrl + "/keywords", body, Map.class);
        return response != null ? (List<String>) response.get("keywords") : List.of();
    }

    private static String sha256(String input) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
