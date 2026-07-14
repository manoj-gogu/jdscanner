package com.jdscanner.controller;

import com.jdscanner.model.MatchResult;
import com.jdscanner.service.MatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping("/match")
    public ResponseEntity<?> match(@RequestBody Map<String, String> body) {
        String resume = body.get("resume");
        String jd = body.get("jd");
        if (resume == null || jd == null)
            return ResponseEntity.badRequest().body(Map.of("error", "resume and jd fields are required"));
        try {
            MatchResult result = matchService.match(resume, jd);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
