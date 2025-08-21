// src/main/java/.../ai/CaseResult.java
package com.example.JDK.caseview;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CaseResult {
    private String id;
    private String title;
    private String caseNumber;
    private String court;
    private String judgedAt;
    private String summary;
    private float  score; // 유사도 점수(검색 점수)

    // --- API 응답용 DTO ---
    public record CaseResultDto(
            String id,
            String title,
            String court,
            String caseNumber,
            String judgedAt,
            String summary,
            double score,
            String detailUrl
    ) {
        public static CaseResultDto from(CaseResult r) {
            String id = (r.getId() != null) ? r.getId() : "";
            return new CaseResultDto(
                    id,
                    r.getTitle(),
                    r.getCourt(),
                    r.getCaseNumber(),
                    r.getJudgedAt(),
                    r.getSummary(),
                    r.getScore(),
                    "/view/lawcases/" + id
            );
        }
    }
}
