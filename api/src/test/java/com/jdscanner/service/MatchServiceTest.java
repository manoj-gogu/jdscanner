package com.jdscanner.service;

import com.jdscanner.model.MatchResult;
import com.jdscanner.storage.MatchRepository;
import com.jdscanner.storage.ResultCache;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class MatchServiceTest {

    private final ResultCache cache = mock(ResultCache.class);
    private final MatchRepository repository = mock(MatchRepository.class);
    private final RestTemplate restTemplate = mock(RestTemplate.class);
    private final MatchService service = new MatchService(cache, repository, restTemplate);

    @Test
    void cacheHitSkipsScoringAndStorage() throws Exception {
        MatchResult cached = new MatchResult("abc", 50.0, List.of("java"), List.of("react"));
        when(cache.get(anyString())).thenReturn(Optional.of(cached));

        assertEquals(cached, service.match("resume", "jd"));
        verifyNoInteractions(restTemplate, repository);
    }

    @Test
    void cacheMissScoresThenStoresAndCaches() throws Exception {
        when(cache.get(anyString())).thenReturn(Optional.empty());
        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
            .thenReturn(Map.of("keywords", List.of("java")))
            .thenReturn(Map.of("keywords", List.of("java", "react")));

        MatchResult result = service.match("resume", "jd");

        assertEquals(50.0, result.score());
        assertEquals(List.of("react"), result.missingSkills());
        verify(repository).save(result, "resume", "jd");
        verify(cache).put(result);
    }
}
