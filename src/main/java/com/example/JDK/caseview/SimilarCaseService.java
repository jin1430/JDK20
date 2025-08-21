// src/main/java/.../ai/SimilarCaseService.java
package com.example.JDK.caseview;

import com.example.JDK.entity.Post;
import com.example.JDK.service.PostService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.ko.KoreanAnalyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.*;
import org.apache.lucene.search.*;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.ByteBuffersDirectory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SimilarCaseService {

    private final ObjectMapper objectMapper;
    private final PostService postService;

    private Directory directory;
    private Analyzer analyzer;
    private IndexSearcher searcher;

    // 인덱스에 사용할 필드들
    private static final String F_ID       = "id";
    private static final String F_TITLE    = "title";
    private static final String F_SUMMARY  = "summary";
    private static final String F_FULLTEXT = "full_text";
    private static final String F_KEYWORDS = "keywords";
    private static final String F_COURT    = "court";
    private static final String F_CASE_NO  = "caseNumber";
    private static final String F_JUDGED   = "judgedAt";

    @PostConstruct
    public void init() throws Exception {
        analyzer  = new KoreanAnalyzer();     // 한국어 분석기
        directory = new ByteBuffersDirectory();       // 메모리 색인 (1,000건이면 충분)
        IndexWriterConfig config = new IndexWriterConfig(analyzer);
        try (IndexWriter writer = new IndexWriter(directory, config)) {

            // JSON 로드
            ClassPathResource res = new ClassPathResource("data/cases_2000_long.json");
            try (InputStream is = res.getInputStream()) {
                List<LawCase> cases = objectMapper.readValue(is, new TypeReference<List<LawCase>>(){});

                for (LawCase c : cases) {
                    Document doc = new Document();
                    doc.add(new StringField(F_ID, nvl(c.getId()), Field.Store.YES));
                    doc.add(new TextField(F_TITLE, nvl(c.getTitle()), Field.Store.YES));
                    doc.add(new TextField(F_SUMMARY, nvl(c.getSummary()), Field.Store.YES));
                    doc.add(new TextField(F_FULLTEXT, nvl(c.getFullText()), Field.Store.NO)); // 길어서 저장 X
                    doc.add(new TextField(F_KEYWORDS, String.join(" ", optList(c.getKeywords())), Field.Store.YES));
                    doc.add(new StoredField(F_COURT, nvl(c.getCourt())));
                    doc.add(new StoredField(F_CASE_NO, nvl(c.getCaseNumber())));
                    doc.add(new StoredField(F_JUDGED, nvl(c.getJudgedAt())));
                    writer.addDocument(doc);
                }
            }
            writer.commit();
        }
        DirectoryReader reader = DirectoryReader.open(directory);
        searcher = new IndexSearcher(reader);
    }

    // 게시글 기준 유사 판례 Top-N
    public List<CaseResult> findSimilarToPost(Long postId, int k) {
        Post post = postService.getPostById(postId);
        if (post == null) return List.of();

        String queryText = (nvl(post.getTitle()) + " " + stripHtml(nvl(post.getContent()))).trim();
        if (queryText.isBlank()) return List.of();

        try {
            // 필드별 가중치(제목/키워드/요약을 조금 더 가중)
            Map<String,Float> boosts = new HashMap<>();
            boosts.put(F_TITLE,   2.0f);
            boosts.put(F_KEYWORDS,1.6f);
            boosts.put(F_SUMMARY, 1.4f);
            boosts.put(F_FULLTEXT,1.0f);

            MultiFieldQueryParser parser =
                    new MultiFieldQueryParser(
                            new String[]{F_TITLE, F_KEYWORDS, F_SUMMARY, F_FULLTEXT},
                            analyzer,
                            boosts
                    );

            // 게시글 내용이 그대로 쿼리가 되므로 이스케이프
            Query q = parser.parse(MultiFieldQueryParser.escape(queryText));

            TopDocs top = searcher.search(q, k);
            List<CaseResult> results = new ArrayList<>();

            for (ScoreDoc sd : top.scoreDocs) {
                Document d = searcher.doc(sd.doc);
                results.add(new CaseResult(
                        d.get(F_ID),
                        d.get(F_TITLE),
                        d.get(F_CASE_NO),
                        d.get(F_COURT),
                        d.get(F_JUDGED),
                        d.get(F_SUMMARY),
                        sd.score
                ));
            }
            // 점수 내림차순 (보통 이미 정렬되어 옴)
            return results.stream()
                    .sorted(Comparator.comparing(CaseResult::getScore).reversed())
                    .collect(Collectors.toList());

        } catch (Exception e) {
            return List.of();
        }
    }

    private static String nvl(String s){ return (s==null)? "": s; }
    private static List<String> optList(List<String> l){ return (l==null)? List.of(): l; }
    private static String stripHtml(String html){ return html.replaceAll("<[^>]+>", " "); }
}
