// src/main/java/.../ai/SimilarCaseController.java
package com.example.JDK.caseview;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai")
public class SimilarCaseController {

    private final SimilarCaseService similarCaseService;

    @GetMapping("/similar-cases/{postId}")
    public List<CaseResult> getSimilar(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "10") int limit
    ){
        return similarCaseService.findSimilarToPost(postId, limit);
    }

    @GetMapping("/api/ai/similar-cases/{postId}")
    public ResponseEntity<List<CaseResult.CaseResultDto>> similar(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "10") int limit
    ) {
        List<CaseResult> results = similarCaseService.findSimilarToPost(postId, limit);
        List<CaseResult.CaseResultDto> out = results.stream()
                .map(CaseResult.CaseResultDto::from)
                .toList();
        return ResponseEntity.ok(out);
    }
}
